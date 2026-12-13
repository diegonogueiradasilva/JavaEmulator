package ru.playsoftware.j2meloader.input;

import android.content.Context;
import android.graphics.Color;
import android.util.SparseIntArray;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * AbyssME Mod4: assistente de mapeamento botão por botão.
 *
 * Percorre cada botão do teclado virtual Java (L, R, setas, OK, 1-9, *, 0, #)
 * um por um: o usuário aperta o botão desejado do gamepad/teclado físico/
 * Bluetooth e o pareamento é feito na hora, avançando para o próximo.
 * Tocar num botão virtual pula direto para ele. Nada é pré-reconhecido:
 * sem parear, o botão físico não faz nada no jogo.
 */
public final class JavaPadMapperView extends LinearLayout {
    public interface Listener {
        void save(SparseIntArray bindings);
        void cancel();
    }

    private static final int BG = 0xFF101218;
    private static final int PANEL = 0xFF1A1E28;
    private static final int KEY_BG = 0xFF20242C;
    private static final int ACCENT = 0xFF0066FF;
    private static final int TEXT = 0xFFE6EDF3;
    private static final int MUTED = 0xFF9AA7B8;

    private final Listener listener;
    private final SparseIntArray bindings = new SparseIntArray();
    private final Button[] virtualButtons = new Button[JavaPadMapping.count()];
    private final TextView progress;
    private final TextView prompt;
    private final TextView current;
    private final TextView diag;
    private int index;
    private boolean finished;
    private boolean axisLatch;

    public JavaPadMapperView(Context context, String title, SparseIntArray initial, Listener listener) {
        super(context);
        this.listener = listener;
        if (initial != null) {
            for (int i = 0; i < initial.size(); i++) {
                bindings.put(initial.keyAt(i), initial.valueAt(i));
            }
        }
        setOrientation(VERTICAL);
        setBackgroundColor(BG);
        int pad = dp(14);
        setPadding(pad, pad, pad, pad);

        TextView heading = text("Mapear controle — " + title, 20, TEXT, true);
        addView(heading);
        TextView explain = text("Sem perfil e sem botão pré-reconhecido: aperte no controle ou teclado "
                + "o botão de cada tecla virtual, um por um. O que não for pareado não aciona o jogo. "
                + "Funciona mesmo com o teclado virtual oculto.", 14, MUTED, false);
        addView(explain);

        progress = text("", 15, ACCENT, true);
        progress.setPadding(0, dp(10), 0, 0);
        addView(progress);
        prompt = text("", 22, TEXT, true);
        prompt.setGravity(Gravity.CENTER);
        prompt.setPadding(0, dp(6), 0, dp(2));
        addView(prompt);
        current = text("", 15, MUTED, false);
        current.setGravity(Gravity.CENTER);
        addView(current);
        // Mod5 (revisão Gemini): painel de teste de entrada — mostra o último
        // botão/eixo apertado para o usuário confirmar o que o controle envia.
        diag = text("Teste de entrada: aperte um botão do controle…", 12, 0xFF7CFC90, false);
        diag.setBackgroundColor(0xFF000000);
        diag.setPadding(dp(6), dp(4), dp(6), dp(4));
        addView(diag);
        setFocusable(false);
        setFocusableInTouchMode(false);

        ScrollView scroll = new ScrollView(context);
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(VERTICAL);
        scroll.addView(column);
        addView(scroll, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));

        // Teclado virtual: L/R, direcional com OK, numérico.
        column.addView(row(0, 1));
        column.addView(row(-1, 2, -1));
        column.addView(row(4, 6, 5));
        column.addView(row(-1, 3, -1));
        column.addView(row(7, 8, 9));
        column.addView(row(10, 11, 12));
        column.addView(row(13, 14, 15));
        column.addView(row(16, 17, 18));

        LinearLayout actions1 = actionRow();
        actions1.addView(action("← Voltar", v -> step(-1)));
        actions1.addView(action("Pular →", v -> step(1)));
        actions1.addView(action("Apagar vínculo", v -> {
            JavaPadMapping.unbindVirtual(bindings, JavaPadMapping.VIRTUAL_KEYS[index]);
            finished = false;
            refresh();
        }));
        addView(actions1);

        LinearLayout actions2 = actionRow();
        actions2.addView(action("Apagar tudo", v -> {
            bindings.clear();
            index = 0;
            finished = false;
            refresh();
        }));
        actions2.addView(action("Cancelar", v -> listener.cancel()));
        Button save = action("Salvar", v -> listener.save(bindings.clone()));
        save.setBackgroundColor(ACCENT);
        save.setTextColor(Color.WHITE);
        actions2.addView(save);
        addView(actions2);

        refresh();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(getContext());
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        return view;
    }

    private LinearLayout actionRow() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        row.setPadding(0, dp(8), 0, 0);
        return row;
    }

    private Button action(String label, OnClickListener click) {
        Button button = new Button(getContext());
        button.setText(label);
        button.setTextColor(TEXT);
        button.setBackgroundColor(PANEL);
        button.setAllCaps(false);
        button.setFocusable(false);
        button.setFocusableInTouchMode(false);
        button.setOnClickListener(click);
        LinearLayout.LayoutParams params = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(dp(3), 0, dp(3), 0);
        button.setLayoutParams(params);
        return button;
    }

    /** Linha do teclado virtual; -1 é espaço vazio. */
    private LinearLayout row(int... indexes) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        row.setPadding(0, dp(3), 0, dp(3));
        for (int i : indexes) {
            if (i < 0) {
                View spacer = new View(getContext());
                spacer.setLayoutParams(new LayoutParams(0, dp(52), 1f));
                row.addView(spacer);
                continue;
            }
            Button button = new Button(getContext());
            button.setAllCaps(false);
            button.setTextColor(TEXT);
            button.setFocusable(false);
            button.setFocusableInTouchMode(false);
            button.setOnClickListener(v -> {
                index = i;
                finished = false;
                refresh();
            });
            LinearLayout.LayoutParams params = new LayoutParams(0, dp(52), 1f);
            params.setMargins(dp(3), 0, dp(3), 0);
            button.setLayoutParams(params);
            virtualButtons[i] = button;
            row.addView(button);
        }
        return row;
    }

    private void step(int delta) {
        int next = index + delta;
        if (next < 0) next = 0;
        if (next >= JavaPadMapping.count()) {
            finished = true;
        } else {
            index = next;
            finished = false;
        }
        refresh();
    }

    private void refresh() {
        int virtual = JavaPadMapping.VIRTUAL_KEYS[index];
        int physical = JavaPadMapping.physicalFor(bindings, virtual);
        progress.setText(finished
                ? "Configuração terminada — toque em Salvar"
                : "Botão " + (index + 1) + " de " + JavaPadMapping.count());
        prompt.setText(finished
                ? "Todos os botões percorridos"
                : "Aperte o botão para:  " + JavaPadMapping.VIRTUAL_LABELS[index]);
        current.setText(physical == 0
                ? "Sem vínculo (não aciona o jogo)"
                : "Pareado com: " + JavaPadMapping.inputName(physical));
        for (int i = 0; i < virtualButtons.length; i++) {
            Button button = virtualButtons[i];
            if (button == null) continue;
            int bound = JavaPadMapping.physicalFor(bindings, JavaPadMapping.VIRTUAL_KEYS[i]);
            button.setText(JavaPadMapping.VIRTUAL_LABELS[i]
                    + (bound == 0 ? "" : "\n" + JavaPadMapping.inputName(bound)));
            button.setTextSize(bound == 0 ? 18 : 13);
            button.setBackgroundColor(i == index && !finished ? ACCENT : KEY_BG);
            button.setTextColor(i == index && !finished ? Color.WHITE : TEXT);
        }
    }

    private void capture(int physical) {
        if (finished || physical == 0) return;
        JavaPadMapping.bind(bindings, physical, JavaPadMapping.VIRTUAL_KEYS[index]);
        if (index + 1 >= JavaPadMapping.count()) {
            finished = true;
            refresh();
        } else {
            index++;
            refresh();
        }
    }

    /** Captura qualquer botão físico (gamepad, teclado, Bluetooth). */
    public boolean handleKey(KeyEvent event) {
        int bound = JavaPadMapping.virtualFor(bindings, event.getKeyCode());
        android.view.InputDevice dev = event.getDevice();
        diag.setText("Teste de entrada: código " + event.getKeyCode() + " ("
                + JavaPadMapping.inputName(event.getKeyCode()) + ") · aparelho "
                + event.getDeviceId() + (dev != null ? " " + dev.getName() : "")
                + " · " + (event.getAction() == KeyEvent.ACTION_DOWN ? "apertou" : "soltou")
                + " · vinculado a: " + (bound == 0 ? "nada" : labelFor(bound)));
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0
                && !JavaPadMapping.isReserved(event.getKeyCode())) {
            capture(event.getKeyCode());
        }
        return true;
    }

    /** Captura eixos: analógicos, direcional (hat) e gatilhos. */
    public void captureAxes(MotionEvent event) {
        float lx = event.getAxisValue(MotionEvent.AXIS_X);
        float ly = event.getAxisValue(MotionEvent.AXIS_Y);
        float rx = Math.abs(event.getAxisValue(MotionEvent.AXIS_Z)) >= Math.abs(event.getAxisValue(MotionEvent.AXIS_RX))
                ? event.getAxisValue(MotionEvent.AXIS_Z) : event.getAxisValue(MotionEvent.AXIS_RX);
        float ry = Math.abs(event.getAxisValue(MotionEvent.AXIS_RZ)) >= Math.abs(event.getAxisValue(MotionEvent.AXIS_RY))
                ? event.getAxisValue(MotionEvent.AXIS_RZ) : event.getAxisValue(MotionEvent.AXIS_RY);
        float hx = event.getAxisValue(MotionEvent.AXIS_HAT_X);
        float hy = event.getAxisValue(MotionEvent.AXIS_HAT_Y);
        float lt = Math.max(event.getAxisValue(MotionEvent.AXIS_LTRIGGER),
                event.getAxisValue(MotionEvent.AXIS_BRAKE));
        float rt = Math.max(event.getAxisValue(MotionEvent.AXIS_RTRIGGER),
                event.getAxisValue(MotionEvent.AXIS_GAS));
        boolean neutral = Math.abs(lx) < 0.35f && Math.abs(ly) < 0.35f
                && Math.abs(rx) < 0.35f && Math.abs(ry) < 0.35f
                && Math.abs(hx) < 0.35f && Math.abs(hy) < 0.35f && lt < 0.35f && rt < 0.35f;
        if (neutral) {
            axisLatch = false;
            return;
        }
        if (axisLatch || finished) return;
        int code = axisCode(lx, ly, ControllerInput.STICK_UP, ControllerInput.STICK_DOWN,
                ControllerInput.STICK_LEFT, ControllerInput.STICK_RIGHT,
                ControllerInput.STICK_UL, ControllerInput.STICK_UR,
                ControllerInput.STICK_DL, ControllerInput.STICK_DR);
        if (code == 0) code = axisCode(rx, ry, ControllerInput.RIGHT_STICK_UP, ControllerInput.RIGHT_STICK_DOWN,
                ControllerInput.RIGHT_STICK_LEFT, ControllerInput.RIGHT_STICK_RIGHT,
                ControllerInput.RIGHT_STICK_UL, ControllerInput.RIGHT_STICK_UR,
                ControllerInput.RIGHT_STICK_DL, ControllerInput.RIGHT_STICK_DR);
        if (code == 0 && Math.abs(hx) > 0.6f) code = hx < 0 ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT;
        if (code == 0 && Math.abs(hy) > 0.6f) code = hy < 0 ? KeyEvent.KEYCODE_DPAD_UP : KeyEvent.KEYCODE_DPAD_DOWN;
        if (code == 0 && lt > 0.6f) code = KeyEvent.KEYCODE_BUTTON_L2;
        if (code == 0 && rt > 0.6f) code = KeyEvent.KEYCODE_BUTTON_R2;
        if (code != 0) {
            axisLatch = true;
            diag.setText("Teste de entrada: eixo " + JavaPadMapping.inputName(code)
                    + " · aparelho " + event.getDeviceId());
            capture(code);
        }
    }

    private static String labelFor(int virtual) {
        for (int i = 0; i < JavaPadMapping.VIRTUAL_KEYS.length; i++) {
            if (JavaPadMapping.VIRTUAL_KEYS[i] == virtual) return JavaPadMapping.VIRTUAL_LABELS[i];
        }
        return String.valueOf(virtual);
    }

    private static int axisCode(float x, float y, int up, int down, int left, int right,
                                int ul, int ur, int dl, int dr) {
        boolean l = x < -0.6f, r = x > 0.6f, u = y < -0.6f, d = y > 0.6f;
        if (u && l) return ul;
        if (u && r) return ur;
        if (d && l) return dl;
        if (d && r) return dr;
        if (u) return up;
        if (d) return down;
        if (l) return left;
        if (r) return right;
        return 0;
    }
}
