# AGENTS.md

## Repository scope
- This is a Fabric Java mod named `Vanilla+ Mailboxes`.
- Java sources: `Fabric mod/src/main/java/com/burgertown/mailbox/` (`client/` for rendering, `mixin/` for mixins).
- Build module: `Fabric mod/`; run Gradle commands from the repository root or that module.
- Java source target: Java 25.
## Versions and build
- Minecraft: `26.4-rc-2`
- Fabric Loader: `0.20.1`
- Fabric API: `0.169.2+26.4`
- Loom: `1.20.0-alpha.37`
- Exact build command from the repository root: `cd "Fabric mod"; .\gradlew.bat build`
- The Gradle Wrapper and generated outputs live in `Fabric mod/`; use `gradlew.bat`, not a system Gradle installation.
## Registries and entry points
- `MailboxMod` is the common initializer and registers blocks, items, `MAILBOX_BLOCK_ENTITY`, sound events, the handshake payload, server handshake handling, and creative-tab items.
- Blocks and items use dynamic wood/metal variant names through `Registry.register`.
- `MailboxBlockEntity` is a `BaseContainerBlockEntity`; `MailboxBlock` is a `BaseEntityBlock`.
- `HandshakePayload` defines the custom client/server handshake payload.
- `MailboxClient` is the client initializer, block-entity renderer registration, special item renderer registration, networking receiver, and unsupported-server client handling.
## Core gameplay sources
- `MailboxBlock.java`: block behavior, facing, redstone output, interaction, and block entity creation.
- `MailboxBlockEntity.java`: inventory, open/flag animation state, lock/name support, and block entity events.
- `MailboxSupport.java`: client/server handshake support and mailbox item/container detection.
- `MailboxMod.java`, `HandshakePayload.java`, `AnimationState.java`: registration and payload/state support.
## Client rendering sources
- `MailboxRenderer.java`, `MailboxRenderState.java`: block entity rendering and extracted animation state.
- `MailboxAnimation.java`, `AnimationClip.java`: door/flag animation playback and JSON clips.
- `MailboxDoorModel.java`, `MailboxFlagModel.java`, `ModelQuads.java`: dynamic model geometry.
- `MailboxDoorItemRenderer.java`: special mailbox door item rendering.
- `MailboxResources.java`: guarded JSON/resource loading for rendering.
## Mixins and scripts
- Mixins: `BlockBehaviourMixin.java`, `ConnectionMixin.java`, `MailboxBlockEntityRenderersMixin.java`, `MailboxSpecialModelRenderersMixin.java`, `RedstoneWireBlockMixin.java`.
- Script: `Fabric mod/scripts/generate-variants.ps1`.

## Mod resources
- Root resource filenames: `fabric.mod.json`, `vanilla_plus_mailboxes.accesswidener`, `vanilla_plus_mailboxes.mixins.json`, `assets/vanilla_plus_mailboxes/sounds.json`.
- Keep data and asset edits under `Fabric mod/src/main/resources/`; this module also contains `assets/vanilla_plus_mailboxes/animations/` and data for `minecraft` and `vanilla_plus_mailboxes`.

## Strict path rules
- Skip `client/` unless visual, model, or animation changes are explicitly requested.
- Update this `AGENTS.md` whenever adding, renaming, or removing Java files or scripts (keep strictly under 45 lines).
- Do not search or read raw asset/build folders: `Blockbench/`, `Minecraft assets/`, `Modrinth/`, `Sounds/`, `Textures/`, `Fabric mod/.gradle/`, or `Fabric mod/build/`.
- Never use those folders as source evidence for code changes or documentation; inspect only the files named in this AGENTS.md and relevant `Fabric mod/` source/resource files.
