Minecraft 1.21.1 Fabric, Java 21, Gradle 8.8.
Build: gradle build
Output: build/libs/shieldcombo-1.0.0.jar (not the sources jar).
Install Fabric Loader and Fabric API for 1.21.1; put the built jar in .minecraft/mods.
H: while pointing at a living entity, if blocking, use an axe then a mace after 5 ticks if still targeting it. Otherwise use mace. No totem/crystal logic in this version. Server rules and reach/cooldowns still apply. Source not compiled or tested here.
