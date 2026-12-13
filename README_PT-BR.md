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

### Controles (gamepad/Bluetooth) — mod5
- **Jogos Java: mapeamento reescrito do zero, sem perfis e sem nenhum botão pré-reconhecido.** Sem parear, o gamepad/teclado físico não aciona nada no jogo.
- **Assistente botão por botão**: percorre cada tecla do teclado virtual (L, R, setas, OK, 1-9, *, 0, #) uma por uma; aperte no controle/teclado o botão desejado e o pareamento é feito na hora, avançando para o próximo. Dá para pular, voltar, tocar numa tecla virtual para ir direto a ela, apagar um vínculo ou apagar tudo, e salvar no fim.
- Vale para **qualquer botão** de gamepad, teclado físico e Bluetooth (inclusive `BUTTON_1..16` pelo código cru), direcional, analógicos, diagonais e gatilhos. Os vínculos ficam salvos **por jogo** e funcionam **com o teclado virtual oculto**.
- Para mapear: abra o jogo, menu do jogo → controles → mapeamento (ou configurações do jogo → mapeamento). O SELECT não abre mais nada sozinho.
- **Mod5 (revisão do Gemini):** corrigida a causa das falhas anteriores — ao salvar, o mapeamento caía numa prévia reversível que não gravava e desfazia sozinha em 20 segundos. Agora o Salvar grava de verdade na hora, os botões do assistente não roubam o foco do gamepad e há um **painel de teste de entrada** mostrando o último botão apertado (código, aparelho e vínculo).
- Outras plataformas (Symbian/handheld) mantêm o sistema de mapeamento delas.

### Modo desempenho
- Automático, **desempenho máximo** (performance sustentada + maior taxa de atualização) ou economia de bateria, por jogo.

### Tema
- Tema **AMOLED** (fundo preto puro) já vem no original e continua selecionável nas configurações de aparência.

## Como compilar
O workflow `.github/workflows/build-apk.yml` compila no GitHub Actions: baixa as fontes Symbian da release oficial, restaura e gera o APK ARM64 completo, publicado na release deste fork.
