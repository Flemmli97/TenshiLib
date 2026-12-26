TenshiLib 2.4.1
================
- Missing model/animation print stacktrace now
- Add some more helper for model and animation utils

TenshiLib 2.4.0
================
- Rewrite model system to not use vanillas internally anymore
  - Now allows per face uv for geo models

TenshiLib 2.3.1
================
- Add tick event on fabric
- Update custom vertex element handling to be easier to use
- Add render callback for e.g. tooltips for suggestion widget
- Better error when loading models/animations
- Add custom FollowEntity behavior
- Fix some molang vars using wrong values
- Fix suggestion widget selection
- Fix entity data syncing using wrong values sometimes
- Fix attachments loading on fabric
- Backport fix for MC-273361 invisible entities with teleporting cause some of my mods use this

TenshiLib 2.3.0.b
================
- Fix neoforge toml

TenshiLib 2.3.0
================
- Adds sphere & cylinder rendering logic
- Update advanced particle scaling, color and position interpolation
- Add ParticleTypeRegisterEvent event
- Add ExtendedEntityModel for some basic features
- Update attachment system with more generics for better sanity checks
- Fix math parse breaking with brackets at beginning
- Add tag modification event
- Change atlas blurring to use shaders instead. Should fix various incompat with texture blurring
- Fix projectile hit detection to use correct vanilla call
- Add dynamic bedrock molang queries for animations
- Fix playanimation behaviour nullpointer

TenshiLib 2.2.5
================
- Fix error with some animation parsing
- Add registry alias support
- Add more `TargetPosition` helper

TenshiLib 2.2.4.b
================
- Fabric: Fix attachment registry not always initialized

TenshiLib 2.2.4
================
- Fix animation interpolation
- Allow setting animation speed directly
- Fix expression variable regex
- Add round func to expression

TenshiLib 2.2.3
================
- Add attachment shortcut

TenshiLib 2.2.2
================
- Update model handling
- Update beam renderer
- Add crossplatform attachment system

TenshiLib 2.2.1
================
- Add mob effect extension
  - Allows syncing some effects to client which isn't done for non players
- Some AI stuff

TenshiLib 2.2.0
================
- Advanced particle system allowing customizable particle movements etc.
- Multipart entity base
- Change shader blurr to atlas instead of shader
- Add crossplat shader registration
- Fabric: Add entity start tracking event (yes fapi has one but its at head...)
- Fabric: Fix separate transform
- Fix synced entity data
- Some internal changes
- Add mob effect extension

TenshiLib 2.1.3
================
- Add neos separate transform model for fabric
- Add clamp, exp, floor, ceil func

TenshiLib 2.1.2
================
- Add some things for extending VertexFormatElement for shaders
- Fix using wrong registry ops for datapack stuff
- Add syncable entity data system cause vanillas is limited

TenshiLib 2.1.1
================
- Attack chain behaviour resolves chain only when needed. Fixes some incorrect states
- MoveToAttackTarget stops if entity is touching target now
- Fix list widget incorrectly calculating padding

TenshiLib 2.1.0
================
- Adding a whole bunch more to the math parser

TenshiLib 2.0.0
================
- Added all changes from 1.18 branch v 1.9.0+
- Big refactoring of the codebase
- Mods using past versions will NOT WORK using this!
- Removed json config system. (Use some config mod now like forge config api port)
- Implement bedrock geo model files
  - Models are now defined via json files and thus changeable via resource pack
- Updated animation file parsing
  - Now supports particle and sound keyframes
- Serverside animated action now datadriven
- Removed animated goal attack system and replaced it with brains using Smart Brain Lib
- Fabric registration is now deferred
- Added CommonSetupEvent on fabric mimicking neo's

TenshiLib 1.8.2.b
================
- Fix fabric packets

TenshiLib 1.8.2
================
- Fix packets not being optional

TenshiLib 1.8.1.b
================
- Update to 1.21.1  
~~- Update neoforge~~

TenshiLib 1.8.1
================
- Add registry callback for new registries

TenshiLib 1.8.0
================
- Update to 1.20.6. Refactoring lots of things too

TenshiLib 1.7.7
================
- Send animation data on tracking
- Add some particle effects for patreon
- Rewrite spawneggs to extend vanilla spawneggs

TenshiLib 1.7.6
================
- Allow keyset access for registry wrapper

TenshiLib 1.7.5
================
- Fix mirrored animation

TenshiLib 1.7.4
================
- Change interpolation between animations 
- Fix math evaluator for animation

TenshiLib 1.7.3
================
- Rewrote how animations are interpolated in between

TenshiLib 1.7.2
================
- Use generic list class for list config. Fixes some config crashes

TenshiLib 1.7.1
================
- Fix nullpointer crash in gui
- Add some more hooks for extended weapons and aoe weapons
- Lots of fixed and changes for animations
- Various internal changes

TenshiLib 1.7.0
================
- Expanding upon animation system to allow interpolation in between
- Add system to allow entity to customize riding entities
- Internal breaking changes
- Fix various rendering things
- Fix some entity raytracing issues

TenshiLib 1.6.16
================
- Update to 1.20.1  
<i>
  - ~~Update forge version to 45.0.59. Removes some (common) now unneeded stuff~~
  </i>
 
TenshiLib 1.6.15
================
- Update to 1.19.4
<i>
  - Add itemstack and entity sensitive version to some stuff
  - Add a color slider and alpha support for patreon effects
  </i>

TenshiLib 1.6.14
================
- Fix patreon data getter not being async

TenshiLib 1.6.13
================
- Null check for json config
- Other internal stuff
- Add support for dynamic armor texture on fabric. Forge has it already

TenshiLib 1.6.11
================
- Animation interpolation
- Internal changes
- Add comments for enum config values

TenshiLib 1.6.10
================
- Fix nullpointer with empty item tag config

TenshiLib 1.6.9
================
- Fix bug with negatives in math expressions
- ItemStack sensitive spawnegg colors

TenshiLib 1.6.8
================
- Forge: Fixing problems with capability loading on player clone

TenshiLib 1.6.7
================

- Fixes for "special" weapons
- Fix registry name not set for custom registries
- Fix nested path with json config
- Change ItemTagWrapper to use tag keys

TenshiLib 1.6.6
================
- Internal changes and fixes

TenshiLib 1.6.5
================
- Fix crash with packets

TenshiLib 1.6.4
================
- Fixes and improvements. Mostly internal
- Add cloth config screen creation for CommentedJsonConfig system
- Simple math expressions for animated entities
- Add patreon benefits

TenshiLib 1.6.3
================
- More helper methods
- Fix crash on fabric
- fix json config issues

TenshiLib 1.6.2
================
- 1.18.2

TenshiLib 1.6.1
================
- Fix nullpointer with config sometimes

TenshiLib 1.6.0
================
- Save json configs after loading
- Rewritten json config a bit (breaking change for mods using it)
- More registry extensions etc.

TenshiLib 1.5.0
================
- Internal changes
- Simple registry system for future uses

TenshiLib 1.4.0
================
- Port to 1.18