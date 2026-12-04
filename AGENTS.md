# AGENTS.md: como manter os modpacks

Instruções para a IA (Claude Code ou outra) que for mexer neste repositório. O dono pede mods novos em linguagem natural ("coloca o mod X", "quero algo de cozinha", "o jogo está travando") e espera que a IA faça tudo: pesquisar, adicionar, otimizar, testar, versionar e publicar. Leia este arquivo inteiro antes de mexer.

Responda sempre em português do Brasil. Não use travessão (o caractere "—") em nenhum texto: nem nas respostas, nem em commits, nem no histórico do pack.

## O que é este repositório

Dois modpacks NeoForge 1.21.1 e o launcher **Lareira**, que instala e atualiza os packs a partir deste repositório público.

| Pack | Config | Lock | Overrides | Manifesto | Pasta no launcher oficial |
|---|---|---|---|---|---|
| Chalé & Engrenagens (cozy, PC fraco, o principal) | `cozy.json` | `cozy.lock.json` | `overrides-cozy/` | `manifest/chale.json` | `.minecraft-chale` |
| Trilhos & Engrenagens (tech, Create e trens) | `mods.json` | `lock.json` | (nenhum) | `manifest/trilhos.json` | `.minecraft-trilhos` |

- `build.py`: resolve os mods no Modrinth (API v2), puxa as dependências obrigatórias, acusa incompatibilidades declaradas, gera o lock, o `.mrpack` em `dist/` e o manifesto em `manifest/`.
- `manifest/`: é **o que os jogadores recebem**. O launcher lê `manifest/index.json` e `manifest/<id>.json` direto do branch `main` no GitHub. Fazer push em `main` com manifesto novo = publicar a atualização para todo mundo. Nunca faça push de manifesto não testado.
- `mods-proprios/`: mods feitos aqui (o **Lareira Fixes** tem os nossos consertos). Para criar, consertar ou mudar o comportamento de um mod, use a skill **lareira-moder** (`.claude/skills/lareira-moder/SKILL.md`). O `ferramentas/montar_mod.py` compila; o `.jar` vai versionado em `mods-proprios/jars/`, o Lareira baixa do `raw.githubusercontent.com` e **um jar publicado nunca muda**.
- `launcher/`: código do Lareira (Node 24, sem dependências). Só mexa nele se o pedido for sobre o launcher.
- `ferramentas/testar_servidor.py`: teste automático de servidor (seção "Testar").
- `dist/` e `.teste/` estão no `.gitignore` (têm os .jar). O `.mrpack` da versão atual precisa existir em `dist/` para o teste e para `build.py --manifesto`; se não existir, rode `python build.py cozy.json`.

Comandos: no Windows use `python` (3.10+); no WSL/Linux use `python3`. Node 24+ só para o launcher.

## Quem joga e como

- O dono hospeda pelo **Minecraft Launcher oficial** (pasta `%APPDATA%\.minecraft-chale`). PC forte, usa shaders BSL, render 24, simulação 16 por escolha própria.
- A esposa joga pelo **TLauncher** com conta offline, num PC **fraco**. Ela é jogadora casual: o pack precisa ser simples de usar e leve.
- Multiplayer por LAN via EasyLAN, conectando pelo IP do Tailscale (100.x). Host e cliente **precisam estar exatamente na mesma versão do pack**; versões diferentes dão "channel missing on the server side".
- **Nunca** instale nem rode o modo TLauncher no PC do dono: o TLauncher dele usa a `.minecraft` com mods Fabric 26.3 que não podem ser tocados.

## Fluxo para pedido de mod novo

1. **Entender o pedido.** Se o dono pediu uma categoria ("algo de cozinha"), pesquise 2 ou 3 candidatos e escolha o mais leve e mais mantido, explicando a escolha em uma linha. Se pediu um mod específico, use esse.
2. **Pesquisar no Modrinth antes de editar qualquer coisa** (`https://api.modrinth.com/v2/project/<slug>` e `/project/<slug>/version`):
   - Existe build **NeoForge 1.21.1**? Sem isso, não entra. Não use builds Forge, Fabric ou "Sinytra Connector".
   - Ela é `release`? Beta/alpha só se não houver alternativa, e diga isso ao dono.
   - Dependências obrigatórias: quantas e quais. Cada uma é peso a mais.
   - Incompatibilidades declaradas e issues abertas recentes com crash envolvendo mods que já estão no pack (Create, Sodium, Iris, Aeronautics/Sable, Carry On, Storage Drawers, Another Furniture, GraveStone).
   - `client_side` / `server_side`: mods só de cliente não vão para o servidor (o `build.py` cuida disso pelo campo `env`).
   - Mod que não está no Modrinth (só CurseForge) **não entra**: o build só pega de lá (a exceção são os nossos, em `mods-proprios/`). Avise o dono e sugira alternativa. Exemplos já conferidos: Mining Gadgets e Building Gadgets não existem no Modrinth.
   - Licença `All Rights Reserved` sem permissão de modpack: tudo bem, porque o launcher baixa do Modrinth e não redistribui o arquivo.
3. **Avaliar o custo de desempenho** (seção "Otimizar"). Se for pesado para o PC fraco, diga isso antes e proponha a versão leve ou uma config que reduza o custo.
4. **Editar o config do pack** (`cozy.json` por padrão; `mods.json` só se o pedido for para o Trilhos):
   - Coloque o slug no grupo certo de `"mods"` (Nucleo, Addons do Create, Tecnologia, Magia e Fazenda, Ferramentas, Veiculos, Comidas, Animais, Mundo, Decoracao, Storage, Qualidade de vida, Facilitadores, Performance). Crie grupo novo só se nenhum servir.
   - Não liste dependências: o `build.py` resolve sozinho (aparecem no grupo "Dependencias" do lock).
   - Precisa fixar versão? Use `"pins": {"slug": "version_number exato"}` e documente o motivo em "Armadilhas conhecidas".
5. **Subir a versão** em `"version"` (seção "Versionamento") e escrever a entrada nova no **topo** de `"historico"`.
6. **Gerar**: `python build.py cozy.json`. Leia a saída inteira. `conflito: A x B` ou `sem build NeoForge` param o processo: resolva antes de seguir.
7. **Revisar o diff do lock** (`git diff cozy.lock.json`): além do mod novo, o build sobe a versão de **todos** os outros mods para a release mais nova. Liste no histórico os mods importantes que mudaram de versão (Create, Sodium, Iris, Aeronautics, AE2). Se algum update grande for arriscado e você não puder testar, fixe a versão anterior com `pins`.
8. **Testar** (seção "Testar"). Sem teste de servidor OK, não publica.
9. **Publicar**: commit e push (seção "Publicar"). Depois diga ao dono, curto: o que entrou, o que mudou, se precisa de algo dele (ex.: abrir o jogo para testar o cliente), e lembre que host e esposa precisam clicar em **Atualizar** no Lareira antes de jogar juntos.

Pedido para **remover** mod: mesmo fluxo, sem os passos 2 e 3. No histórico, em `incompativel`, avise o que some do mundo (blocos e itens do mod removido viram ar ou somem do inventário).

Pedido de **correção de crash ou travamento**: vá para "Diagnosticar" antes de mexer na lista de mods.

## Versionamento

Versão do pack em `MAIOR.MENOR.CORRECAO`:

- **CORRECAO** (1.2.6 -> 1.2.7): só correção de crash, troca de config, remoção de mod quebrado, update de mods sem mod novo.
- **MENOR** (1.2.6 -> 1.3.0): qualquer mod novo ou grupo novo.
- **MAIOR** (1.x -> 2.0.0): troca de versão do Minecraft ou do NeoForge major, ou mudança que exige mundo novo.

Se o dono pedir um número específico ("faz a 1.2.7"), use o número dele, mesmo que a regra acima sugira outro.

Toda versão publicada fica disponível como "anterior" no launcher na versão seguinte (o `build.py` copia a versão que estava no manifesto para `"anteriores"`; `"manter_anteriores": N` no json guarda mais). Por isso:

- **Nunca** apague nem edite à mão `manifest/*.json`. Sempre gere pelo `build.py`.
- **Nunca** gere a mesma versão duas vezes com conteúdo diferente depois de publicada. Errou depois do push? Suba a CORRECAO.
- Antes do push, se precisar refazer, rode `git checkout manifest/` e gere de novo, senão a versão nova vira "anterior" dela mesma. (O `build.py` só guarda como anterior versões menores que a atual, mas o manifesto local tem que ser o publicado.)
- `python build.py cozy.json --congelado` faz hotfix: mantém exatamente os mods da versão publicada (precisa do `.mrpack` dela em `dist/`) e só troca os mods próprios, configs e ajustes. Use quando o conserto é urgente e não dá para testar updates de outros mods no cliente.
- `python build.py cozy.json --manifesto` regenera só o manifesto a partir do `.mrpack` existente, sem buscar mods. Use para corrigir texto do histórico **antes** do push.

### Entrada de histórico

```json
{
  "versao": "1.3.0",
  "data": "AAAA-MM-DD",
  "titulo": "Curto, o tema da versão",
  "novidades": ["O que entrou, em linguagem de jogador", "Mods que mudaram de versão e importam"],
  "compativel": ["Mundos da 1.2.6 abrem normalmente"],
  "incompativel": ["Não conecta com quem está na 1.2.6: quem joga junto precisa atualizar junto", "Avisos reais de quebra"]
}
```

É isso que o jogador lê na tela de novidades do launcher. Escreva para a esposa do dono entender: nada de nome de arquivo .jar, nada de jargão. `incompativel` sempre traz a linha de multiplayer quando a lista de mods mudou.

Versões maiores podem usar o formato rico (Lareira 1.1.0+), como a 1.3.0: `"mensagem"` (abertura, aceita `\n`), `"secoes": [{"titulo", "itens", "fotos": [{"url", "legenda"}]}]` no lugar de `"novidades"`, `"despedida"` e `"tema": "natal"` (borda de bengala doce). O `build.py` gera `novidades` a partir das seções para o Lareira 1.0.0, que não conhece seções nem fotos. Fotos: só `https://cdn.modrinth.com/...` (o launcher descarta outras); use as miniaturas `_350.webp` da galeria do mod (`/v2/project/<slug>` campo `gallery`) e olhe a imagem antes de escolher.

## Otimizar

O alvo do Chalé é o **PC fraco**. Regras:

- Antes de adicionar, pergunte-se: mexe em geração de mundo, entidades por tick ou renderização? Esses são os caros. Decoração, comida e QoL costumam ser baratos.
- Mods de worldgen pesados ficam fora do Chalé (Tectonic foi tirado de propósito). Estruturas novas: prefira as que usam o Structure Layout Optimizer bem (YUNG's, Towns and Towers).
- Mods que adicionam muitas entidades ou mobs com IA complexa: cuidado, e confira se AI Improvements e Entity Culling cobrem.
- Shaders ficam **desligados por padrão** no Chalé (`"shaders_enabled": false`). Não mude isso.
- Grupo Performance atual (não remova sem motivo forte): sodium, sodium-extra, reeses-sodium-options, lithium, ferrite-core, modernfix, immediatelyfast, entityculling, moreculling, dynamic-fps, badoptimizations, fastsuite, fastworkbench, fastfurnace, ksyxis, clumps, lmd, alternate-current, ai-improvements, neruina, modelfix, spark, packet-fixer, structure-layout-optimizer, zfastnoise, chunky, colorwheel.
- Mod novo de otimização: confira se não duplica um que já existe (ex.: dois mods de culling, dois de pathfinding) e se é compatível com Sodium 0.8+ e Iris.
- Config que deixa mais leve: coloque o arquivo em `overrides-cozy/config/` (vale para instalação nova) **e** uma regra em `"ajustes"` do `cozy.json` (`{"arquivo", "de", "para"}`), que o launcher aplica também em quem já tem o pack instalado com a config antiga. Os ajustes atuais (EasyLAN offline, livro de receitas, radar do Xaero, Flywheel FLAT, Sable 160, maxBlocksMoved 16384, limites do Quick Skin, canhões sem dano em bloco, aviso de explosão do reator nuclear) devem continuar.
- Pacotes de recursos (ex.: Fresh Animations) vão em `"resourcepacks"` do `cozy.json`. O `build.py` põe no `.mrpack` e no campo `"pacotes"` do manifesto, **nunca** em `"arquivos"`: o Lareira 1.0.0 recusa o manifesto inteiro se `"arquivos"` tiver algo fora de `mods/` e `shaderpacks/`. Só o Lareira 1.1.0+ instala `pacotes`. Eles vêm desligados (o pack não mexe no `options.txt`): o jogador liga em Opções > Pacotes de recursos.
- Configs de servidor do NeoForge 1.21.1 ficam em `config/`, não em `saves/*/serverconfig`.
- Não mexa em `options.txt` nem em RAM do jogador. O launcher calcula a RAM pelo PC (3 a 6 GB).

## Testar

Ordem mínima para toda versão nova:

1. **Build limpo**: `python build.py cozy.json` sem conflito.
2. **Servidor** (obrigatório, automático):
   ```
   python ferramentas/testar_servidor.py cozy.json
   ```
   Instala o servidor NeoForge em `.teste/`, coloca só os mods de servidor, gera um mundo novo e desliga. Precisa terminar com `RESULTADO: OK`. Se falhar, leia o log que ele aponta: a primeira exceção com nome de mod geralmente é a culpada. Mixin que falha também conta como falha. Na primeira vez baixa o Java 21 e uns 400 MB de mods (fica em cache).
3. **Manifesto e launcher**: `node launcher/teste.js` (sem internet) tem que dizer `tudo certo`. Confira que `manifest/<id>.json` tem a versão nova e a anterior em `"anteriores"`.
4. **Cliente**: a IA não consegue abrir o jogo. Peça ao dono, numa frase: "abre o Lareira, clica em Atualizar, entra num mundo de teste e me avisa". Depois leia `%APPDATA%\.minecraft-chale\logs\latest.log` (no WSL: `/mnt/c/Users/<usuario>/AppData/Roaming/.minecraft-chale/logs/latest.log`) e `crash-reports/`. Teste o que o mod novo faz e o que já quebrou antes: **Shift + botão direito** em bloco e em baú (Carry On), abrir a bancada (livro de receitas), uma contraption do Create andando, e entrar na LAN com a esposa se possível.
5. Se o teste de cliente não aconteceu ainda, publique mesmo assim só se o servidor passou, e diga claramente ao dono que o cliente não foi testado.

## Diagnosticar crash ou travamento

1. Peça o que aconteceu e quando (abrindo o jogo, gerando mundo, ao clicar em algo, ao conectar na LAN).
2. Leia o crash report mais recente e o `latest.log` da pasta do jogo. Procure a primeira exceção, `Mixin apply failed`, `Caused by`, e nomes de mod no stack trace.
3. **Config corrompida**: o PC do dono desliga sozinho às vezes (Kernel-Power 41, problema de energia/hardware, não do pack). Isso deixa arquivos de `config/` só com bytes nulos, que derrubam mods em cascata (ex.: spark com config nula gera o falso erro "sodium_extra not found in ModList"). Procure arquivos em `config/` cujo conteúdo é todo `\x00` e mova para uma pasta `_corrompidos-DATA` fora de `config/`; o mod recria o arquivo.
4. "channel missing on the server side" na LAN = versões diferentes entre host e cliente. Os dois atualizam pelo Lareira.
5. Mod culpado identificado: conserte com mixin no Lareira Fixes (skill lareira-moder), remova ou fixe a versão boa (`pins`), suba CORRECAO, registre em "Armadilhas conhecidas".
6. Travamento (não crash): peça ao dono para rodar `/spark profiler start`, jogar 1 a 2 minutos, `/spark profiler stop` e mandar o link.

## Publicar

```
git add -A
git commit -m "Chalé 1.3.0: <resumo curto>"
git push
```

- Commit com o autor `ramosbezzu <ramosbezzu@users.noreply.github.com>` (já configurado neste clone). Nunca use e-mail pessoal: o repositório é público.
- Em até uns 5 minutos todo Lareira aberto mostra "Atualizar".
- Não crie tag para versão de pack. Tag `launcher-vX.Y.Z` é só para versão nova do launcher (ver `README.md`) e dispara o build no GitHub Actions.
- **Versão nova do launcher sempre leva changelog**: entrada no topo de `launcher/historico.json` (`versao`, `data`, `titulo`, `novidades`), escrita para a esposa do dono entender. É o que o Lareira mostra depois de se atualizar sozinho e o que vira nota do release. Siga a ordem do `README.md` (tag, esperar o release, só então anunciar com `build.py --manifesto`). Se o `.mrpack` do Chalé não estiver em `dist/`, `python build.py mods.json --manifesto` também regrava o `index.json`; confira com `git diff manifest/` que só ele mudou.
- O `.mrpack` em `dist/` não vai para o git. Se o dono pedir o arquivo para outro launcher, ele está em `dist/`.

## Armadilhas conhecidas (não repita)

- **Steam 'n' Rails** fixado em `0.3.0-beta.2+neoforge-mc1.21.1`: a 0.2.1 é anterior ao fix de crash com Create 6.0.10.
- **Create** parou na 1.21.1: é por isso que o pack é 1.21.1. Não suba o Minecraft.
- **hoe-scythes** REMOVIDO: crasha no carregamento ("Cannot get config value before config is loaded"). O Instrumentus substitui (foice, martelo 3x3, paxel).
- **carryon-aeronautics-compat** REMOVIDO: a 1.1.1 falha o mixin no Carry On 2.2.6.13 e crasha com Shift + botão direito. Não recoloque sem checar versão.
- **Sable** (do Create Aeronautics) exige Sodium >= 0.8.12 e Create [6.0.10, 6.1.0). Update do Create para 6.1 quebra o Aeronautics: confira antes.
- **Create Aeronautics** tem defeito visual com shaders Iris. **Colorwheel** é necessário para o Flywheel funcionar com shaders.
- Patches que ficam por causa do Aeronautics: `create-aeronautics-compatability` (Another Furniture, Storage Drawers) e `gravestone-and-sable-compatibility-patch`.
- **Iron Chests** não tem build NeoForge 1.21.1. O Sophisticated Storage já cobre baús melhores.
- **FastWorkbench** esconde o livro de receitas por padrão; o pack força `"Remove Recipe Book Button"=false` (a esposa sentiu falta).
- **EasyLAN** vem com `online-mode=true`; o pack força `false` para a conta offline do TLauncher conseguir entrar.
- Tirados de propósito do Chalé por desempenho ou foco: Tectonic, Diesel Generators, Power Loader. O Create Crafts & Additions voltou na 1.3.0 a pedido do dono (junto com o Create: New Age e o Create: Solarpunk).
- **Create Big Cannons** vem com `damageRestriction = "ALL_DAMAGE"`; o pack força `NO_DAMAGE` (tiro acerta mob, não quebra construção) em `createbigcannons-server.toml`. O dono pediu para proteger as construções no mundo compartilhado.
- **Create: Solarpunk** tem um "aquecimento global" que vira o bioma em deserto morto perto de fornalhas e motores. Vem desligado (`[global_warming] enabled = false`); deixe assim.
- **Fresh Animations** precisa do Entity Model Features (que puxa o Entity Texture Features). Não use a extensão de jogador do Fresh Animations: ela troca o modelo do player e pode brigar com as skins do Quick Skin.
- **Better Animations Collection** REMOVIDO (1.4.1): troca o modelo de quase todos os bichos (porco, vaca, aldeão, cavalo, golem, zumbi, aranha...) por classes próprias, e o Fresh Animations/EMF fica por baixo sem aparecer. Não recoloque enquanto o Fresh Animations estiver no pack.
- **QuarryPlus** e **Additional Enchanted Miner** são o mesmo mod (Kotori316), slug `additional-enchanted-miner`. Usa energia FE (Create New Age, Crafts & Additions, Immersive Engineering).
- **Create: Fishery Industry** não existe no Modrinth (só CurseForge): não entra.
- **Create Nuclear**: o reator explode, quebra blocos e cria bioma irradiado; não há opção para proteger construções. O pack só liga o aviso antes da explosão (`warn_all_players = true` em `createnuclear-server.toml`). Se o dono pedir proteção total, a saída é tirar o mod.
- O **Strut Your Stuff** (biblioteca do Create: Bits 'n' Bobs) gera no servidor 1 linha ERROR de `RenderSystem for invalid dist DEDICATED_SERVER`: é mixin de cliente pulado, o servidor sobe normal (1.4.1).
- O Sable avisa no log que não achou `ViewFinderAccess$Block` do Vista (mixin de compatibilidade opcional). É só aviso, o servidor sobe normal (1.3.0).
- **Iris Bonk** e **Veil Bonk** (1.4.0, do mesmo autor do Vista e do Supplementaries, só de cliente): corrigem objetos de mods que ficam pretos com shader Iris e defeitos conhecidos do Veil. O Veil Bonk exige o **Veil** avulso, feito para a 4.5.2; o Sable já traz o Veil 4.3.2 embutido (aceita `[4.3.2,)`), então o Veil 4.5.2 avulso passa a valer no lugar dele, no cliente e no servidor. Se o Aeronautics ou a TV do Vista derem defeito visual depois de update do Veil, fixe `veil` em `pins` ou tire o Veil Bonk.
- **MrCrayfish's Furniture Refurbished** (eletrodomésticos com eletricidade) não existe no Modrinth: não entra.
- **Skins**: o **Skin Restorer** não serve, porque não funciona no TLauncher (ele sobrescreve o sistema de skins do cliente). O pack usa o **Quick Skin** (cliente e servidor, sincroniza pelo próprio mod, menu na tela inicial e na pausa). Os limites de 128x128 e 1 MB em `quickskin-server.json` são de propósito, por causa do PC fraco.
- **Cozinha**: Cooking for Blockheads (funcional, lê receitas de todos os mods de comida) e Delicious Kitchen Appliances (micro-ondas, fogão, lava-louças) convivem bem; o servidor sobe sem erro novo com os dois (1.2.7).
- **Create 6.0.10, `mf.axis is null`** em `ContinuousOBBCollider.collideMany` (1.4.2): item parado exatamente no centro de um bloco de contraption (broca na polia, elevador, rolamento, Deployer) derruba o servidor, e o mundo não abre mais porque o crash se repete ao carregar o chunk. Issue #10218, corrigido no Create depois da 6.0.10. O **Lareira Fixes** conserta; ele exige Create `[6.0.10,6.0.11)`, então quando o Create subir o jogo avisa e o mixin precisa ser revisto. Não adicione `createobbcollisioncrashfix` nem `create_collision_fix`: é o mesmo conserto.
- **Pins da 1.5.0** (versões grandes que a IA não conseguiu testar no cliente): `quick-skin` na 4.2.0 (a 5 pode mudar o `quickskin-server.json` e as skins do TLauncher), `vista_tv` na 5.6.9 (a 6 é major e o Sable tem compatibilidade com o Vista), `badoptimizations` na 2.4.1 (a 3 é major e mexe na renderização). Para soltar: teste no cliente, confira as configs e os `"ajustes"`.
- **EasyLAN**: o autor apagou a v1.6a do Modrinth; a 1.5.0 usa a v1.6 (a chave `online-mode` do `easylan.cfg` continua a mesma). O **spark** `1.10.124-neoforge` é o mesmo arquivo (mesmo sha1) da antiga `1.10.124-neoforge-1.21.1`: o Modrinth só renomeou a versão, não precisa de pin.
- **Frutas em biomas de mod**: Fruits Delight, Bountiful Fares, Rustic Delight e as macieiras do Vinery listam quase só biomas do vanilla, e quase nada nascia nos biomas do BOP e do Terralith. O **Lareira Colheita** (mod nosso só de dados) põe grupos de biomas (`lareira_colheita:floresta_temperada`, `campo`, `frio`, `tropical`, `pantano`, `quente_seco`, `deserto`, `praia`) dentro das tags desses mods. Use só tag (nunca biome modifier novo com a mesma feature: duplicar feature num bioma pode dar "Feature order cycle"). As verduras do Farmer's Delight já nasciam bem (usam tags largas e temperatura). Não existe addon no Modrinth que faça isso para 1.21.1.
- **Lareira Sílex** (mod nosso só de dados): Triturador/Mó do Create, 1 sílex = 50% pólvora e 50% redstone; Compactador, 64 blocos de sílex do Supplementaries = 70% diamante e 30% bloco de carvão. As chances do Create são independentes (pode vir os dois ou nenhum). Receita de bacia aceita no máximo 64 ingredientes e a bacia guarda 64 de um item.
- Mod nosso sem código Java usa `modLoader = "lowcodefml"`; o `montar_mod.py` pula o `javac` quando não há `.java`.
- **Lareira Biomassa** (1.6.0, pedido do dono): palha (Farmer's Delight) na Mó, no Triturador ou no Crusher do IE vira Biomassa do Crafts & Additions; Biomassa (C&A e Solarpunk) queima 1600 pelo data map `neoforge:furnace_fuels`, e o Blaze Burner aceita qualquer item com tempo de queima; Pelota de Biomassa queima 20000 (balde de lava) pelo `FurnaceFuelBurnTimeEvent`, porque o C&A fixa 6400 no código e o data map não pega; Óleo de Semente vira Cooking Oil do Rustic Delight (Misturador aquecido: garrafa + 250 mB; fornalha ou ventilador com lava: 1 balde = 4). A fornalha come o balde, o ventilador devolve.
- **Sobrescrever receita de outro mod**: arquivo com o mesmo caminho (ex.: `data/createaddition/recipe/compacting/biomass_pellet.json`) no mod nosso, com `ordering = "AFTER"` naquele mod no `neoforge.mods.toml`. O NeoForge empilha os dados dos mods na ordem de carregamento e o último ganha (conferido na 1.6.0).
- **Conferir receita, queima e tag sem abrir o jogo**: depois do `testar_servidor.py`, ponha um mod descartável em `.teste/servidor-chale/mods/` com um ouvinte de `ServerStartedEvent` que imprime `getRecipeManager().byKey(id)`, `getBurnTime` e o tamanho das tags, suba o servidor de novo e apague o jar. O classpath do `montar_mod.py` não tem os remendos do NeoForge no `ItemStack`: para `getBurnTime` e afins, faça cast para `IItemStackExtension`.
- A pasta portátil antiga (`Chale-e-Engrenagens-<versao>` com `.bat` e `.ps1`) está **aposentada**: o Lareira substitui. Não gere mais.
- **Autoupdate do Lareira** só existe da 1.2.0 em diante. Quem roda 1.0.0 ou 1.1.0 vê só o botão Baixar (link para o GitHub) e precisa baixar a versão nova uma vez à mão. Não mude os nomes dos pacotes do release (`Lareira-<versao>-windows-x64.exe` etc.) nem o `atualizacao.json`: é o que a 1.2.0+ procura para se atualizar.
- **`fs.rmSync` no Windows** (Node 24) falha **calado** quando o caminho tem acento (ex.: `C:\Users\José`): não dá erro e o arquivo fica lá. No `lareira.js` use sempre `apagar()`, nunca `fs.rmSync`.
- **Dois Minecraft Launcher no Windows**: o PC do dono tem o da Microsoft Store (o que ele usa, com a conta) e o clássico em `Program Files (x86)`. Até o Lareira 1.3.0 o Jogar abria o clássico primeiro. Da 1.3.2 em diante a Store ganha (`escolherOficial`), aberta por `shell:AppsFolder`, nunca pelo `.exe` de `C:\XboxGames`. Não inverta essa ordem.
- **Lareira instalado no Windows** (1.3.2+): o programa roda de `%LOCALAPPDATA%\Programs\Lareira\Lareira.exe` e os atalhos apontam para lá. Até a 1.3.0 o atalho do dono abria um 1.0.0 esquecido nessa pasta enquanto a versão nova ficava em Downloads, e parecia que o autoupdate não funcionava. Atalhos são criados pela cópia instalada, não pelo `.exe` baixado: ele sai antes de o PowerShell terminar.
- **Testar o autoupdate de verdade**: `LAREIRA_HOME` (casa falsa), `LAREIRA_MANIFESTO` (pasta local), `LAREIRA_RELEASES` (servidor http local com `launcher-vX.Y.Z/atualizacao.json` e o pacote) e `--sem-janela` rodam o ciclo inteiro sem tocar na instalação real. Não defina `LAREIRA_TESTE`, que desliga o autoupdate e a instalação. Em shell, não use `pkill -f`/`pgrep -f` com o caminho do teste: casa com o próprio shell e derruba o comando.
- **Cache do raw.githubusercontent.com**: cada servidor do CDN guarda o arquivo do `main` por até 5 minutos, e `cache: 'no-store'` ou `?parametro` na URL não passam por cima. Até o Lareira 1.3.2, quem abria logo depois do push via a versão anterior como "mais nova". Da 1.3.3 em diante o Lareira pergunta o commit do `main` ao git (`info/refs`, sem cache) e baixa o manifesto daquele commit (`baseAtual()`); só cai para o `main` se o git não responder. Não volte a ler o manifesto direto do `main`.
- Gravação de `config.json`, `launcher_profiles.json` e afins no `lareira.js`: sempre por `gravar()`/`gravarJSON()` (arquivo temporário e troca), por causa dos desligamentos do PC do dono.
- O clone do WSL pode estar com o e-mail pessoal no `git config`: confira `git config user.email` antes de commitar (tem que ser `ramosbezzu@users.noreply.github.com`).

Ao descobrir uma armadilha nova, adicione aqui no mesmo commit da correção.
