# AbyssME Mod (fork do diego)

Fork do [AbyssME](https://github.com/EriArk/JavaEmulator) 1.0.0-rc.2 com melhorias, feito para instalar **ao lado do AbyssME original**, sem desinstalar ele.

- Pacote: `io.github.diegonogueiradasilva.abyssmemod` (nome na tela: **AbyssME Mod**)
- Licença: GPL-3.0, igual ao original.

## Melhorias deste fork

### Filtros de imagem
- Efeitos de tela novos: **Scanlines, CRT, Grade, Vinheta e NTSC**, além dos LCD Soft/Classic que já existiam, com intensidade ajustável e por jogo.
- Ajuste de cor por jogo: **saturação (cores vivas), contraste, brilho e gama** (50% a 200%).
- **Upscale** selecionável: nenhum (pixel perfeito), suave (bilinear), FSR com nitidez e xBRZ, além do CRT EasyMode e da interpolação que já existiam.
- Escala inteira, proporção, rotação e orientação continuam nas configurações de exibição.

### Controles (gamepad/Bluetooth)
- Perfis automáticos por plataforma: **Java ME, Symbian S60v2, S60v3, S60v5, Symbian^3/Anna/Belle, N-Gage 1 e N-Gage 2**.
- Sub-configurações por estilo de jogo: **corrida, luta, plataforma, tiro/FPS, RPG, esporte e puzzle**.
- Vários perfis salvos por jogo, mapeamento manual preservado; os perfis novos entram também nos jogos já instalados.
- **Mapeamento toque-para-mapear**: na tela de mapeamento, toque no botão virtual (tecla do celular Java) e depois aperte o botão do gamepad para vincular; vale para botões, direcional, analógicos, diagonais e gatilhos, e salva no perfil do jogo.
- Controles Bluetooth genéricos que enviam `BUTTON_1..16` são normalizados para A/B/X/Y/L1/R1/L2/R2/Select/Start/L3/R3; o mapeamento funciona com o teclado virtual oculto.

### Modo desempenho
- Automático, **desempenho máximo** (performance sustentada + maior taxa de atualização) ou economia de bateria, por jogo.

### Tema
- Tema **AMOLED** (fundo preto puro) já vem no original e continua selecionável nas configurações de aparência.

## Como compilar
O workflow `.github/workflows/build-apk.yml` compila no GitHub Actions: baixa as fontes Symbian da release oficial, restaura e gera o APK ARM64 completo, publicado na release deste fork.
