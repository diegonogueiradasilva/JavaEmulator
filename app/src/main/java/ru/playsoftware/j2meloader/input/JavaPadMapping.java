package ru.playsoftware.j2meloader.input;

import android.util.SparseIntArray;
import android.view.KeyEvent;

/**
 * AbyssME Mod4: mapeamento de gamepad/teclado físico para jogos Java,
 * reescrito do zero a pedido do diego.
 *
 * Não existe perfil, preset nem botão pré-reconhecido: o único vínculo que
 * vale é o que o usuário pareou, botão por botão, no teclado virtual.
 * O mapa guardado por jogo é: código físico (KeyEvent cru, ou código de
 * eixo negativo do ControllerInput) -> tecla virtual MIDP.
 * Mapa vazio = nenhum botão físico aciona o jogo.
 */
public final class JavaPadMapping {
    private JavaPadMapping() { }

    /** Botões virtuais do teclado Java, na ordem do assistente guiado. */
    public static final String[] VIRTUAL_LABELS = {
            "L", "R",
            "↑", "↓", "←", "→", "OK",
            "1", "2", "3", "4", "5", "6", "7", "8", "9",
            "*", "0", "#"
    };

    /** Teclas MIDP correspondentes (Canvas.KEY_*). */
    public static final int[] VIRTUAL_KEYS = {
            -6, -7,                 // KEY_SOFT_LEFT, KEY_SOFT_RIGHT
            -1, -2, -3, -4, -5,     // KEY_UP, KEY_DOWN, KEY_LEFT, KEY_RIGHT, KEY_FIRE
            '1', '2', '3', '4', '5', '6', '7', '8', '9',
            '*', '0', '#'
    };

    public static int count() { return VIRTUAL_KEYS.length; }

    /** Vincula físico->virtual removendo duplicidades dos dois lados. */
    public static void bind(SparseIntArray bindings, int physical, int virtual) {
        for (int i = bindings.size() - 1; i >= 0; i--) {
            if (bindings.keyAt(i) == physical || bindings.valueAt(i) == virtual) {
                bindings.removeAt(i);
            }
        }
        bindings.put(physical, virtual);
    }

    public static void unbindVirtual(SparseIntArray bindings, int virtual) {
        for (int i = bindings.size() - 1; i >= 0; i--) {
            if (bindings.valueAt(i) == virtual) bindings.removeAt(i);
        }
    }

    /** Código físico vinculado à tecla virtual, ou 0 se não houver. */
    public static int physicalFor(SparseIntArray bindings, int virtual) {
        if (bindings == null) return 0;
        int index = bindings.indexOfValue(virtual);
        return index < 0 ? 0 : bindings.keyAt(index);
    }

    /** Tecla virtual vinculada ao código físico, ou 0 se não houver. */
    public static int virtualFor(SparseIntArray bindings, int physical) {
        return bindings == null ? 0 : bindings.get(physical, 0);
    }

    /** Teclas do sistema que não podem ser vinculadas (escape/volume). */
    public static boolean isReserved(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_BACK
                || keyCode == KeyEvent.KEYCODE_VOLUME_UP
                || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
                || keyCode == KeyEvent.KEYCODE_VOLUME_MUTE
                || keyCode == KeyEvent.KEYCODE_POWER
                || keyCode == KeyEvent.KEYCODE_HOME
                || keyCode == KeyEvent.KEYCODE_UNKNOWN;
    }

    /** Nome curto e legível do botão físico/eixo vinculado. */
    public static String inputName(int physical) {
        switch (physical) {
            case ControllerInput.STICK_UP: return "Analógico E ↑";
            case ControllerInput.STICK_DOWN: return "Analógico E ↓";
            case ControllerInput.STICK_LEFT: return "Analógico E ←";
            case ControllerInput.STICK_RIGHT: return "Analógico E →";
            case ControllerInput.STICK_UL: return "Analógico E ↖";
            case ControllerInput.STICK_UR: return "Analógico E ↗";
            case ControllerInput.STICK_DL: return "Analógico E ↙";
            case ControllerInput.STICK_DR: return "Analógico E ↘";
            case ControllerInput.RIGHT_STICK_UP: return "Analógico D ↑";
            case ControllerInput.RIGHT_STICK_DOWN: return "Analógico D ↓";
            case ControllerInput.RIGHT_STICK_LEFT: return "Analógico D ←";
            case ControllerInput.RIGHT_STICK_RIGHT: return "Analógico D →";
            case ControllerInput.RIGHT_STICK_UL: return "Analógico D ↖";
            case ControllerInput.RIGHT_STICK_UR: return "Analógico D ↗";
            case ControllerInput.RIGHT_STICK_DL: return "Analógico D ↙";
            case ControllerInput.RIGHT_STICK_DR: return "Analógico D ↘";
            case ControllerInput.DPAD_UL: return "Direcional ↖";
            case ControllerInput.DPAD_UR: return "Direcional ↗";
            case ControllerInput.DPAD_DL: return "Direcional ↙";
            case ControllerInput.DPAD_DR: return "Direcional ↘";
            default:
                String name = KeyEvent.keyCodeToString(physical);
                if (name != null && name.startsWith("KEYCODE_")) name = name.substring(8);
                return name == null ? ("Botão " + physical) : name;
        }
    }
}
