/*
 * Copyright 2018-2019 Nikita Shakarun
 * Copyright 2020-2022 Yury Kharchenko
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ru.playsoftware.j2meloader.settings;

import android.content.Intent;
import android.os.Bundle;
import android.util.SparseIntArray;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.io.File;

import ru.playsoftware.j2meloader.R;
import ru.playsoftware.j2meloader.base.BaseActivity;
import ru.playsoftware.j2meloader.config.ProfileModel;
import ru.playsoftware.j2meloader.config.ProfilesManager;
import ru.playsoftware.j2meloader.input.JavaPadMapperView;

/**
 * AbyssME Mod4: mapeamento Java reescrito do zero. Sem perfis e sem botão
 * pré-reconhecido: assistente botão por botão pareando o controle/teclado
 * físico diretamente com cada tecla do teclado virtual, salvo por jogo.
 */
public class KeyMapperActivity extends BaseActivity {
	private ProfileModel params;
	private JavaPadMapperView mapper;

	@Override
	public void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		Intent intent = getIntent();
		String path = intent.getDataString();
		if (path == null) {
			Toast.makeText(this, getString(R.string.helper_mapper_error), Toast.LENGTH_SHORT).show();
			finish();
			return;
		}
		params = ProfilesManager.loadConfig(new File(path));
		if (params == null) {
			Toast.makeText(this, getString(R.string.helper_mapper_error), Toast.LENGTH_SHORT).show();
			finish();
			return;
		}
		mapper = new JavaPadMapperView(this, new File(path).getName(), params.javaPadBindings,
				new JavaPadMapperView.Listener() {
					public void save(SparseIntArray bindings) {
						params.javaPadBindings = bindings;
						params.keyMappingProfiles = null;
						params.keyMappings = null;
						ProfilesManager.saveConfig(params);
						finish();
					}
					public void cancel() { finish(); }
				});
		setContentView(mapper);
	}

	@Override
	public boolean dispatchKeyEvent(KeyEvent event) {
		return mapper != null && mapper.handleKey(event) || super.dispatchKeyEvent(event);
	}

	@Override
	public boolean dispatchGenericMotionEvent(MotionEvent event) {
		if (mapper != null && (event.getSource() & android.view.InputDevice.SOURCE_JOYSTICK) != 0) {
			mapper.captureAxes(event);
			return true;
		}
		return super.dispatchGenericMotionEvent(event);
	}
}
