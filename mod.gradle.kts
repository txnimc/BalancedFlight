// This mod's own build logic, applied to every target after its build.<toolchain>.gradle.kts. The other build files
// (build.*.gradle.kts, buildSrc/, settings.gradle.kts, stonecutter.gradle.kts) belong to the template and are replaced
// by a template sync (dev/template.json), so anything only this mod needs goes here or in the gradle.properties files.

val t = extra["target"] as ModTarget

repositories {
    exclusiveContent {
        forRepository { maven("https://maven.createmod.net") { name = "Create" } }
        filter {
            includeGroup("com.simibubi.create")
            includeGroup("net.createmod.ponder")
            includeGroup("dev.engine-room.flywheel")
            includeGroup("dev.engine-room.vanillin")
        }
    }
    exclusiveContent {
        forRepository { maven("https://maven.ithundxr.dev/snapshots") { name = "Registrate" } }
        forRepository { maven("https://maven.ithundxr.dev/mirror") { name = "RegistrateMirror" } }
        filter { includeGroup("com.tterrag.registrate") }
    }
    exclusiveContent {
        forRepository { maven("https://maven.ryanhcode.dev/releases") { name = "SableCompanion" } }
        filter { includeGroup("dev.ryanhcode.sable-companion") }
    }
}

fun mod(kind: String, coordinate: String) {
    val dependency = dependencies.create(coordinate) as ExternalModuleDependency
    dependency.isTransitive = false
    dependencies.add(t.modConfiguration(kind), dependency)
}

// Create and GeckoLib are required, so they are on the classpath of every run (also with --no-dev-mods). Create's
// published jar has its libraries nested, which a dev run on Forge can't remap: they are listed one by one.
val create = t.prop("deps.create")
val flywheel = t.prop("deps.flywheel")
mod("implementation", "com.simibubi.create:create-${t.mc}:$create:slim")
mod("implementation", "com.tterrag.registrate:Registrate:${t.prop("deps.registrate")}")
mod("implementation", "maven.modrinth:geckolib:${t.prop("deps.geckolib")}")
if (t.loader == "forge") {
    mod("implementation", "net.createmod.ponder:Ponder-Forge-${t.mc}:${t.prop("deps.ponder")}")
    mod("implementation", "dev.engine-room.flywheel:flywheel-forge-${t.mc}:$flywheel")
    // Create brings MixinExtras along on Forge. Its annotation processor writes the mixins' names for the release jar.
    val mixinExtras = "io.github.llamalad7:mixinextras-common:${t.prop("deps.mixinextras")}"
    dependencies.add("compileOnly", mixinExtras)
    dependencies.add("annotationProcessor", mixinExtras)
    dependencies.add("runtimeOnly", "io.github.llamalad7:mixinextras-forge:${t.prop("deps.mixinextras")}")
} else {
    mod("implementation", "net.createmod.ponder:ponder-neoforge:${t.prop("deps.ponder")}")
    mod("implementation", "dev.engine-room.flywheel:flywheel-neoforge-${t.mc}:$flywheel")
    // Sable's API for other mods. Sable brings it along, and it is only called when Sable is installed.
    dependencies.add("compileOnly", "dev.ryanhcode.sable-companion:sable-companion-common-${t.mc}:${t.prop("deps.sable_companion")}")
}
