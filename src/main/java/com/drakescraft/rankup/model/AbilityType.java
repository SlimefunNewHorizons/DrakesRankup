package com.drakescraft.rankup.model;

import lombok.Getter;

@Getter
public enum AbilityType {
    NONE("Ninguna", "&7No special ability active."),
    DOUBLE_DROP("Chemical Research", "&e18% chance to double ore drops."),
    FEATHER_STEP("Acrobat Step", "&b50% less fall damage."),
    ELECTRIC_SPEED("Lightning Transmutation", "&ePassive speed while sprinting, with sparks."),
    BLACK_FLASH("Destello Negro (Black Flash)", "&c15% critical hit chance (x1.5 damage) with dark lightning."),
    MUGEN_DEFENSE("Infinito (Mugen)", "&b25% chance to repel enemy projectiles."),
    CURSED_FLAME("Fuego Maldito", "&4Melee attacks burn the soul."),
    WATER_GRACE("Paso Marino", "&9Endless breath and Dolphin's Grace underwater."),
    HAKI_CONQUEROR("Conqueror's Haki", "&6Stuns and slows nearby hostile mobs when you take damage."),
    DEVIL_FRUIT_GOMU("Fruta Gomu Gomu (Luffy)", "&cGear Second, Third, Fourth and Fifth: elastic bounce, speed and colossal bursts."),
    SANTORYU_ZORO("Estilo Tres Espadas (Santoryu)", "&2Sword mastery (+25% physical damage) and a flying wind slash."),
    ZENKAI_BOOST("Zenkai Saiyajin", "&cRegeneration II and Strength I below 3 hearts (CD: 90s)."),
    SSJ_2("Super Saiyajin 2", "&eAscended golden ki with permanent electric arcs, bio-electricity and Strength II."),
    KAIOKEN("Kaio-ken (x3 / x10 / x20)", "&cDivine multiplier with crimson aura and aerial thrust for 5 minutes."),
    SSJ_GOD("Super Saiyajin God", "&cCrimson divine ki: charging ki with Shift grants regeneration and agility for 5m."),
    SSJ_BLUE("Super Saiyajin Blue", "&9Blue divine ki: charging ki with Shift grants Strength I and Speed II with a plasma aura for 5m."),
    GOHAN_BEAST("Gohan Bestia (Beast)", "&fColossal critical burst (+75%) and Makankosappo with magenta rays for 5m."),
    BROLY_LSSJ("Broly Legendario (LSSJ)", "&aStrength III and full knockback immunity for 5 minutes."),
    VEGETTO_SPIRIT_SWORD("Sword of Light (Vegito)", "&eShift + right click with a sword fires a golden piercing beam up to 14 blocks."),
    KI_FLIGHT("Supersonic Ki Flight", "&bUltra-fast sonic thrust with a shockwave and 10s of flight."),
    SHADOW_EXTRACTION("Shadow Extraction", "&812% chance to summon a temporary shadow soldier when you defeat a mob."),
    SERIOUS_PUNCH("Golpe Serio", "&612% chance for a melee hit to deal a colossal knockback."),
    ULTRA_INSTINCT("Autonomous Ultra Instinct", "&f15% chance to dodge any combat hit (melee or arrow)."),
    MASTERED_ULTRA_INSTINCT("Mastered Ultra Instinct", "&fDodges every attack for 60s with miraculous agility."),
    HAKAI_AURA("Aura of Destruction", "&5Fire immunity and Hakai thorns damage."),
    ULTRA_EGO("Mega Instinto (Ultra Ego)", "&5Power of Destruction for 5m: the lower your health, the higher your damage."),
    KAMI_DIVINE("Presencia Divina", "&6Supreme aura: crown of light, gentle regeneration and hostile intimidation."),

    // ==========================================
    // SISTEMA ONE PIECE: FRUTAS & HAKI & ARMAS
    // ==========================================
    DEVIL_FRUIT_MERA("Fruta Mera Mera (Ace / Sabo)", "&6Full fire immunity, Hiken fire fist and the Dai Enkai: Entei solar sphere."),
    DEVIL_FRUIT_OPE("Fruta Ope Ope (Trafalgar Law)", "&bDeploys ROOM to swap positions (Shambles), levitate (Takt) and cut from within."),
    DEVIL_FRUIT_PIKA("Fruta Pika Pika (Almirante Kizaru)", "&eLight speed: Yata no Kagami jump and Yasakani light barrage."),
    DEVIL_FRUIT_GURA("Fruta Gura Gura (Barbablanca)", "&fA space fissure that shakes the earth and sends massive seismic shockwaves."),
    MAGNETIC_ATTRACTOR("Magnetic Vortex (Jiki Jiki)", "&bA magnet that pulls every dropped item within 200 blocks to you."),
    DANCING_BLADES("Filos Danzantes (Aura Kill)", "&cSwords and axes that float around you and strike on their own."),
    BUSOSHOKU_HAKI("Armament Haki", "&8Impenetrable hardening: +45% melee damage and obsidian protection."),
    KENBUNSHOKU_HAKI("Observation Haki", "&eForesight: 30% chance to dodge enemy attacks automatically."),

    // ==========================================
    // NUEVAS HABILIDADES TIERS 51 - 100
    // ==========================================
    BOOGIE_WOOGIE("Boogie Woogie (Todo)", "&dSwaps your position with your opponent."),
    DISMANTLE_CLEAVE("Corte y Desmantelar (Sukuna)", "&4Invisible spatial cuts that slash nearby enemies."),
    MALEVOLENT_SHRINE("Relicario Maldito", "&4Domain expansion with a barrage of bloody slashes."),
    HOLLOW_PURPLE("Hollow Purple (Murasaki - Gojo)", "&5A sphere of imaginary mass that warps the void and obliterates matter."),
    BANKAI_ZANGETSU("Tensa Zangetsu (Ichigo)", "&8Bankai of extreme speed and dark Getsuga Tensho bursts."),
    KYOKA_SUIGETSU("Hipnosis Absoluta (Aizen)", "&bAn illusory reflection that deflects attacks and confuses attackers."),
    ZANKA_NO_TACHI("Zanka no Tachi (Yamamoto)", "&6Armor of 15 million degrees that burns everything that comes close."),
    CHAINSAW_DEVIL("Demonio Motosierra (Denji)", "&cMotorized rev: fast continuous slashes that restore health with blood."),
    SHADOW_MONARCH_ARMY("Shadow Army (Sung Jin-Woo)", "&8Summons a permanent squad of shadow soldiers to serve you."),
    JAJANKEN_ROCK("Jajanken: Piedra (Gon Adulto)", "&eColossal impact of concentrated aura with brutal seismic knockback."),
    ZERO_HAND_GUANYIN("Mano Cero (Netero)", "&6Final emission of condensed energy of the Guanyin Bodhisattva."),
    HIRAISHIN_TELEPORT("Flying Thunder God (Minato)", "&eInstant jump at the speed of Konoha's Yellow Flash."),
    AMATERASU_TSUKUYOMI("Black Flames of Amaterasu (Itachi)", "&8Hellfire that never goes out, with continuous soul damage."),
    TENGAI_SHINSEI("Tengai Shinsei (Madara)", "&4Summons an orbital meteorite with a devastating impact."),
    BARYON_MODE("Baryon Mode (Naruto)", "&cNuclear energy of concentrated chakra that drains all vitality."),
    GEAR_FIVE_NIKA("Sun God Nika (Luffy Gear 5)", "&fWarrior of Liberation: full elastic bounce, drums of joy and cartoon flight."),
    GURA_GURA_TREMOR("Fruta Gura Gura (Barbablanca)", "&bA blow that cracks space and sends massive seismic shockwaves."),
    KAMISARI_HAKI("Partida Divina (Kamisari - Shanks)", "&cA slash of condensed Conqueror's Haki that breaks all resistance."),
    SPHERE_OF_DESTRUCTION("Sphere of Destruction (Beerus)", "&5A giant orb of pure Hakai that vaporizes enemies and unprotected terrain."),
    STARDUST_BREAKER("Soul Punisher (Gogeta Blue)", "&dMulticolored stardust that purifies and disintegrates negative energy."),
    OMNI_CREATION_ERASE("Supreme Erase and Creation (Omni-Zeno)", "&eOmnipotent authority that can restore or erase existence in an instant.");

    private final String name;
    private final String description;

    AbilityType(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
