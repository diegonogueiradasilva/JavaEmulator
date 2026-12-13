/* Copyright 2026. Licensed under the Apache License, Version 2.0 */
package ru.playsoftware.j2meloader.input;

import android.app.Dialog;
import android.content.Context;
import android.util.SparseIntArray;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import java.util.ArrayList;
import ru.playsoftware.j2meloader.config.ProfileModel;
import ru.playsoftware.j2meloader.R;

/** Edits a detached draft; Save here does not commit the game profile. */
public final class MapperDialog extends Dialog {
    private final View mapperView;
    private final ControllerMapperView mapper;
    private final JavaPadMapperView javaMapper;
    private boolean applied;
    public boolean wasApplied() { return applied; }
    public MapperDialog(Context context, String title, ProfileModel draft, Runnable closed) {
        super(context);
        ru.playsoftware.j2meloader.ui.AppPalette.apply(getContext());
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (draft.platformControls == null) {
            // AbyssME Mod4: jogo Java — mapeamento do zero, botão por botão,
            // sem perfis e sem nenhum botão pré-reconhecido.
            mapper = null;
            javaMapper = new JavaPadMapperView(getContext(), title, draft.javaPadBindings,
                    new JavaPadMapperView.Listener() {
                        public void save(SparseIntArray bindings) {
                            draft.javaPadBindings = bindings;
                            draft.keyMappingProfiles = null;
                            draft.keyMappings = null;
                            applied = true;
                            dismiss();
                        }
                        public void cancel() { dismiss(); }
                    });
            mapperView = javaMapper;
        } else {
            javaMapper = null;
            draft.ensureKeyMappingProfiles();
            mapper = new ControllerMapperView(getContext(), title, draft.keyMappingProfiles, draft.activeKeyMappingProfile,
                    new ControllerMapperView.Listener() {
                        public void save(ArrayList<ProfileModel.KeyMappingProfile> profiles, int active) {
                            draft.keyMappingProfiles = profiles; draft.setActiveKeyMappingProfile(active); applied = true; dismiss();
                        }
                        public void cancel() { dismiss(); }
                    });
            if (ru.playsoftware.j2meloader.ui.ModernPopup.forContext(getContext()) != null) mapper.useQuickPicker(draft.controllerTouchZones);
            mapper.setPlatform(draft.platformControls);
            mapper.setSaveLabel(getContext().getString(R.string.controls_use_mapping));
            mapperView = mapper;
        }
        setContentView(mapperView);
        setOnDismissListener(d -> closed.run());
    }
    @Override public void show() {
        super.show();
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(ru.playsoftware.j2meloader.ui.AppPalette.color(getContext(), ru.playsoftware.j2meloader.R.color.background)));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(5894);
        ru.playsoftware.j2meloader.ui.MenuLayout.fitMapper(getWindow());
        mapperView.getViewTreeObserver().addOnGlobalLayoutListener(() -> ru.playsoftware.j2meloader.ui.MenuLayout.fitMapper(getWindow()));
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (javaMapper != null) return javaMapper.handleKey(event);
        return mapper.handleKey(event) || super.dispatchKeyEvent(event);
    }
    @Override public boolean dispatchGenericMotionEvent(MotionEvent event) {
        if ((event.getSource() & android.view.InputDevice.SOURCE_JOYSTICK) != 0) {
            if (javaMapper != null) javaMapper.captureAxes(event);
            else mapper.captureAxes(event);
            return true;
        }
        return super.dispatchGenericMotionEvent(event);
    }
}
