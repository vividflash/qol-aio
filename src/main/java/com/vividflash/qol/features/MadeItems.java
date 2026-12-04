/*
 * Copyright (c) 2026, vividflash
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.vividflash.qol.features;

import net.runelite.api.gameval.ItemID;

// Items made from a collection log item (repaired, assembled, upgraded, ornamented, imbued or
// combined), protected together with the collection log items. Built from the OSRS wiki recipe
// data and sorted by hand; source and rulings in the dev notes. Grouped by product.
final class MadeItems
{
    static final int[] IDS = {
        // 3rd Age felling axe
        ItemID._3A_AXE_2H,
        // Abyssal bludgeon
        ItemID.ABYSSAL_BLUDGEON,
        // Abyssal dagger (p)
        ItemID.ABYSSAL_DAGGER_P,
        // Abyssal dagger (p+)
        ItemID.ABYSSAL_DAGGER_P_,
        // Abyssal dagger (p++)
        ItemID.ABYSSAL_DAGGER_P__,
        // Abyssal tentacle
        ItemID.ABYSSAL_TENTACLE, ItemID.BR_ABYSSAL_TENTACLE,
        // Adamant felling axe
        ItemID.ADAMANT_AXE_2H,
        // Amulet of air
        ItemID.AMULET_OF_AIR,
        // Amulet of earth
        ItemID.AMULET_OF_EARTH,
        // Amulet of fire
        ItemID.AMULET_OF_FIRE,
        // Amulet of water
        ItemID.AMULET_OF_WATER,
        // Ancient godsword
        ItemID.ANCIENT_GODSWORD, ItemID.BR_ANCIENT_GODSWORD,
        // Ancient wyvern shield
        ItemID.WYVERN_SHIELD, ItemID.WYVERN_SHIELD_UNCHARGED,
        // Aquanite hopper
        ItemID.AQUANITE_HOPPER,
        // Arcane spirit shield
        ItemID.ARCANE,
        // Armadyl godsword
        ItemID.AGS, ItemID.BR_AGS, ItemID.ROTTEN_AGS,
        // Avernic treads (max)
        ItemID.AVERNIC_TREADS_MAX, ItemID.BR_AVERNIC_TREADS,
        // Belle's folly
        ItemID.BELLES_FOLLY,
        // Berserker ring (i)
        ItemID.NZONE_BERZERKER_RING, ItemID.BR_BERZERKER_RING, ItemID.SW_BERZERKER_RING,
        ItemID.PVPA_BERZERKER_RING,
        // Black felling axe
        ItemID.BLACK_AXE_2H,
        // Blessed spirit shield
        ItemID.BLESSED_SPIRIT_SHIELD, ItemID.BR_BLESSED_SPIRIT_SHIELD,
        // Boots of Brimstone
        ItemID.BOOTS_OF_BRIMSTONE,
        // Bow of Faerdhinen (c)
        ItemID.BOW_OF_FAERDHINEN_INFINITE, ItemID.BOW_OF_FAERDHINEN_INFINITE_ITHELL,
        ItemID.BOW_OF_FAERDHINEN_INFINITE_IORWERTH, ItemID.BOW_OF_FAERDHINEN_INFINITE_TRAHAEARN,
        ItemID.BOW_OF_FAERDHINEN_INFINITE_CADARN, ItemID.BOW_OF_FAERDHINEN_INFINITE_CRWYS,
        ItemID.BOW_OF_FAERDHINEN_INFINITE_MEILYR, ItemID.BOW_OF_FAERDHINEN_INFINITE_AMLODD,
        ItemID.BR_BOW_OF_FAERDHINEN, ItemID.BOW_OF_FAERDHINEN_INFINITE_DEADMAN,
        // Brimstone ring
        ItemID.BRIMSTONE_RING,
        // Bronze felling axe
        ItemID.BRONZE_AXE_2H,
        // Bryophyta's staff (uncharged)
        ItemID.NATURE_STAFF_UNCHARGED,
        // Burning claws
        ItemID.BONE_CLAWS, ItemID.BR_BONE_CLAWS,
        // Camphor blowpipe (empty)
        ItemID.CAMPHOR_BLOWPIPE_EMPTY,
        // Catalytic tiara
        ItemID.TIARA_CATALYTIC,
        // Cavalier mask
        ItemID.PIRATE_HAT_CAVALIER_HIGHWAY_MASK,
        // Confliction gauntlets
        ItemID.CONFLICTION_GAUNTLETS,
        // Crystal body
        ItemID.CRYSTAL_CHESTPLATE, ItemID.CRYSTAL_CHESTPLATE_INACTIVE, ItemID.CRYSTAL_CHESTPLATE_HEFIN,
        ItemID.CRYSTAL_CHESTPLATE_ITHELL, ItemID.CRYSTAL_CHESTPLATE_IORWERTH,
        ItemID.CRYSTAL_CHESTPLATE_TRAHAEARN, ItemID.CRYSTAL_CHESTPLATE_CADARN,
        ItemID.CRYSTAL_CHESTPLATE_CRWYS, ItemID.CRYSTAL_CHESTPLATE_AMLODD, ItemID.CRYSTAL_CHESTPLATE_DEADMAN,
        ItemID.BR_CRYSTAL_CHESTPLATE,
        // Crystal helm
        ItemID.CRYSTAL_HELMET, ItemID.CRYSTAL_HELMET_INACTIVE, ItemID.CRYSTAL_HELMET_HEFIN,
        ItemID.CRYSTAL_HELMET_ITHELL, ItemID.CRYSTAL_HELMET_IORWERTH, ItemID.CRYSTAL_HELMET_TRAHAEARN,
        ItemID.CRYSTAL_HELMET_CADARN, ItemID.CRYSTAL_HELMET_CRWYS, ItemID.CRYSTAL_HELMET_AMLODD,
        ItemID.CRYSTAL_HELMET_DEADMAN, ItemID.BR_CRYSTAL_HELMET,
        // Crystal legs
        ItemID.CRYSTAL_PLATELEGS, ItemID.CRYSTAL_PLATELEGS_INACTIVE, ItemID.CRYSTAL_PLATELEGS_HEFIN,
        ItemID.CRYSTAL_PLATELEGS_ITHELL, ItemID.CRYSTAL_PLATELEGS_IORWERTH,
        ItemID.CRYSTAL_PLATELEGS_TRAHAEARN, ItemID.CRYSTAL_PLATELEGS_CADARN, ItemID.CRYSTAL_PLATELEGS_CRWYS,
        ItemID.CRYSTAL_PLATELEGS_AMLODD, ItemID.CRYSTAL_PLATELEGS_DEADMAN, ItemID.BR_CRYSTAL_PLATELEGS,
        // Devout boots
        ItemID.DEVOUT_BOOTS,
        // Double eye patch
        ItemID.DOUBLE_EYE_PATCH,
        // Dragon felling axe
        ItemID.DRAGON_AXE_2H,
        // Dragon hasta
        ItemID.BRUT_DRAGON_SPEAR, ItemID.BRUT_DRAGON_SPEAR_P, ItemID.BRUT_DRAGON_SPEAR_P_,
        ItemID.BRUT_DRAGON_SPEAR_P__, ItemID.BRUT_DRAGON_SPEAR_KP,
        // Dragon hunter lance
        ItemID.DRAGONHUNTER_LANCE,
        // Dragon kiteshield
        ItemID.DRAGON_KITESHIELD,
        // Dragon pickaxe (or) (Trailblazer)
        ItemID.TRAILBLAZER_PICKAXE_NO_INFERNAL, ItemID.TRAILBLAZER_RELOADED_PICKAXE_NO_INFERNAL,
        // Dragon pickaxe (upgraded)
        ItemID.DRAGON_PICKAXE_PRETTY,
        // Dragon platebody
        ItemID.DRAGON_PLATEBODY,
        // Dragon spear(p)
        ItemID.DRAGON_SPEAR_P,
        // Dragon spear(p+)
        ItemID.DRAGON_SPEAR_P_,
        // Dragon spear(p++)
        ItemID.DRAGON_SPEAR_P__,
        // Dragon sq shield
        ItemID.DRAGON_SQ_SHIELD,
        // Dragonfire shield
        ItemID.DRAGONFIRE_SHIELD, ItemID.DRAGONFIRE_SHIELD_UNCHARGED, ItemID.BR_DRAGONFIRE_SHIELD,
        // Dragonfire ward
        ItemID.DRAGONFIRE_WARD, ItemID.DRAGONFIRE_WARD_UNCHARGED,
        // Elidinis' ward (f)
        ItemID.ELIDINIS_WARD_FORTIFIED, ItemID.BR_ELIDINIS_WARD_FORTIFIED,
        // Eternal boots
        ItemID.ETERNAL_BOOTS, ItemID.BR_ETERNAL_BOOTS,
        // Graceful boots (Adventurer)
        ItemID.GRACEFUL_BOOTS_ADVENTURER, ItemID.GRACEFUL_BOOTS_ADVENTURER_WORN,
        // Graceful boots (Fremennik)
        ItemID.GRACEFUL_BOOTS_FREMENNIK, ItemID.GRACEFUL_BOOTS_FREMENNIK_WORN,
        // Graceful boots (Hallowed)
        ItemID.GRACEFUL_BOOTS_HALLOWED, ItemID.GRACEFUL_BOOTS_HALLOWED_WORN,
        // Graceful boots (Trailblazer)
        ItemID.GRACEFUL_BOOTS_TRAILBLAZER, ItemID.GRACEFUL_BOOTS_TRAILBLAZER_WORN,
        // Graceful cape (Adventurer)
        ItemID.GRACEFUL_CAPE_ADVENTURER, ItemID.GRACEFUL_CAPE_ADVENTURER_WORN,
        // Graceful cape (Fremennik)
        ItemID.GRACEFUL_CAPE_FREMENNIK, ItemID.GRACEFUL_CAPE_FREMENNIK_WORN,
        // Graceful cape (Hallowed)
        ItemID.GRACEFUL_CAPE_HALLOWED, ItemID.GRACEFUL_CAPE_HALLOWED_WORN,
        // Graceful cape (Trailblazer)
        ItemID.GRACEFUL_CAPE_TRAILBLAZER, ItemID.GRACEFUL_CAPE_TRAILBLAZER_WORN,
        // Graceful gloves (Adventurer)
        ItemID.GRACEFUL_GLOVES_ADVENTURER, ItemID.GRACEFUL_GLOVES_ADVENTURER_WORN,
        // Graceful gloves (Fremennik)
        ItemID.GRACEFUL_GLOVES_FREMENNIK, ItemID.GRACEFUL_GLOVES_FREMENNIK_WORN,
        // Graceful gloves (Hallowed)
        ItemID.GRACEFUL_GLOVES_HALLOWED, ItemID.GRACEFUL_GLOVES_HALLOWED_WORN,
        // Graceful gloves (Trailblazer)
        ItemID.GRACEFUL_GLOVES_TRAILBLAZER, ItemID.GRACEFUL_GLOVES_TRAILBLAZER_WORN,
        // Graceful hood (Adventurer)
        ItemID.GRACEFUL_HOOD_ADVENTURER, ItemID.GRACEFUL_HOOD_ADVENTURER_WORN,
        // Graceful hood (Fremennik)
        ItemID.GRACEFUL_HOOD_FREMENNIK, ItemID.GRACEFUL_HOOD_FREMENNIK_WORN,
        // Graceful hood (Hallowed)
        ItemID.GRACEFUL_HOOD_HALLOWED, ItemID.GRACEFUL_HOOD_HALLOWED_WORN,
        // Graceful hood (Trailblazer)
        ItemID.GRACEFUL_HOOD_TRAILBLAZER, ItemID.GRACEFUL_HOOD_TRAILBLAZER_WORN,
        // Graceful legs (Adventurer)
        ItemID.GRACEFUL_LEGS_ADVENTURER, ItemID.GRACEFUL_LEGS_ADVENTURER_WORN,
        // Graceful legs (Fremennik)
        ItemID.GRACEFUL_LEGS_FREMENNIK, ItemID.GRACEFUL_LEGS_FREMENNIK_WORN,
        // Graceful legs (Hallowed)
        ItemID.GRACEFUL_LEGS_HALLOWED, ItemID.GRACEFUL_LEGS_HALLOWED_WORN,
        // Graceful legs (Trailblazer)
        ItemID.GRACEFUL_LEGS_TRAILBLAZER, ItemID.GRACEFUL_LEGS_TRAILBLAZER_WORN,
        // Graceful top (Adventurer)
        ItemID.GRACEFUL_TOP_ADVENTURER, ItemID.GRACEFUL_TOP_ADVENTURER_WORN,
        // Graceful top (Fremennik)
        ItemID.GRACEFUL_TOP_FREMENNIK, ItemID.GRACEFUL_TOP_FREMENNIK_WORN,
        // Graceful top (Hallowed)
        ItemID.GRACEFUL_TOP_HALLOWED, ItemID.GRACEFUL_TOP_HALLOWED_WORN,
        // Graceful top (Trailblazer)
        ItemID.GRACEFUL_TOP_TRAILBLAZER, ItemID.GRACEFUL_TOP_TRAILBLAZER_WORN,
        // Granite maul (ornate handle)
        ItemID.GRANITE_MAUL_PLUS, ItemID.GRANITE_MAUL_PRETTY_PLUS,
        // Greenman carving
        ItemID.GREENMAN_WALL_DECORATION,
        // Greenman statue
        ItemID.GREENMAN_STATUE,
        // Guardian boots
        ItemID.GUARDIAN_BOOTS,
        // Hat eyepatch
        ItemID.PIRATE_HAT_EYEPATCH,
        // Heavy ballista
        ItemID.HEAVY_BALLISTA, ItemID.BR_HEAVY_BALLISTA,
        // Iron felling axe
        ItemID.IRON_AXE_2H,
        // Ironwood blowpipe (empty)
        ItemID.IRONWOOD_BLOWPIPE_EMPTY,
        // Kodai wand
        ItemID.KODAI_WAND, ItemID.BR_KODAI_WAND,
        // Lava battlestaff (or)
        ItemID.LAVA_BATTLESTAFF_PRETTY,
        // Light ballista
        ItemID.LIGHT_BALLISTA, ItemID.BR_LIGHT_BALLISTA,
        // Magus ring
        ItemID.MAGUS_RING, ItemID.BR_MAGUS_RING,
        // Malediction ward (or)
        ItemID.MALEDICTION_WARD_PRETTY,
        // Masori body (f)
        ItemID.MASORI_BODY_FORTIFIED, ItemID.BR_MASORI_BODY_FORTIFIED,
        // Masori chaps (f)
        ItemID.MASORI_CHAPS_FORTIFIED, ItemID.BR_MASORI_CHAPS_FORTIFIED,
        // Masori mask (f)
        ItemID.MASORI_MASK_FORTIFIED,
        // Mithril felling axe
        ItemID.MITHRIL_AXE_2H,
        // Mystic dust staff
        ItemID.MYSTIC_DUST_BATTLESTAFF,
        // Mystic lava staff (or)
        ItemID.MYSTIC_LAVA_STAFF_PRETTY,
        // Mystic mist staff
        ItemID.MYSTIC_MIST_BATTLESTAFF,
        // Mystic mud staff
        ItemID.MYSTIC_MUD_STAFF,
        // Mystic smoke staff
        ItemID.MYSTIC_SMOKE_BATTLESTAFF,
        // Mystic steam staff (or)
        ItemID.MYSTIC_STEAM_BATTLESTAFF_PRETTY,
        // Noxious halberd
        ItemID.NOXIOUS_HALBERD, ItemID.BR_NOXIOUS_HALBERD,
        // Odium ward (or)
        ItemID.ODIUM_WARD_PRETTY,
        // Onyx amulet (u)
        ItemID.UNSTRUNG_ONYX_AMULET,
        // Onyx and zenyte jewellery
        ItemID.STRUNG_ONYX_AMULET, ItemID.ENCHANTED_ONYX_RING, ItemID.ENCHANTED_ONYX_AMULET,
        ItemID.JEWL_BESERKER_NECKLACE, ItemID.JEWL_BRACELET_REGEN, ItemID.FURY_ORNAMENT, ItemID.ZENYTE,
        ItemID.ZENYTE_BRACELET, ItemID.ZENYTE_NECKLACE, ItemID.ZENYTE_RING, ItemID.ZENYTE_AMULET,
        ItemID.ZENYTE_BRACELET_ENCHANTED, ItemID.ZENYTE_NECKLACE_ENCHANTED, ItemID.ZENYTE_RING_ENCHANTED,
        ItemID.ZENYTE_AMULET_ENCHANTED, ItemID.ZENYTE_AMULET_ORNAMENT, ItemID.ZENYTE_RING_ENCHANTED_RECOIL,
        ItemID.ZENYTE_NECKLACE_ORNAMENT, ItemID.ZENYTE_BRACELET_ENCHANTED_ORNAMENT,
        // Onyx bracelet
        ItemID.JEWL_ONYX_BRACELET,
        // Onyx necklace
        ItemID.ONYX_NECKLACE,
        // Onyx ring
        ItemID.ONYX_RING,
        // Partyhat & specs
        ItemID.WOM_HEAD,
        // Pegasian boots
        ItemID.PEGASIAN_BOOTS,
        // Pirate hat & patch
        ItemID.PIRATEHAT_EYEPATCH,
        // Primordial boots
        ItemID.PRIMORDIAL_BOOTS,
        // Purging staff
        ItemID.PURGING_STAFF, ItemID.BR_PURGING_STAFF,
        // Rosewood blowpipe (empty)
        ItemID.ROSEWOOD_BLOWPIPE_EMPTY,
        // Rune felling axe
        ItemID.RUNE_AXE_2H,
        // Rune scimitar (guthix)
        ItemID.RUNE_SCIMITAR_GUTHIX,
        // Rune scimitar (saradomin)
        ItemID.RUNE_SCIMITAR_SARADOMIN,
        // Rune scimitar (zamorak)
        ItemID.RUNE_SCIMITAR_ZAMORAK,
        // Saradomin godsword
        ItemID.SGS,
        // Saturated heart
        ItemID.SATURATED_HEART,
        // Seers ring (i)
        ItemID.NZONE_SEER_RING, ItemID.BR_NZONE_SEER_RING, ItemID.SW_SEER_RING, ItemID.PVPA_SEER_RING,
        // Serpentine helm (uncharged)
        ItemID.SERPENTINE_HELM,
        // Spectral spirit shield
        ItemID.SPECTRAL,
        // Staff of Balance
        ItemID.STAFF_OF_BALANCE,
        // Staff of Light
        ItemID.STAFF_OF_LIGHT,
        // Steam battlestaff (or)
        ItemID.STEAM_BATTLESTAFF_PRETTY,
        // Steel felling axe
        ItemID.STEEL_AXE_2H,
        // Top hat & monocle
        ItemID.TOPHAT_MONACLE,
        // Torva full helm
        ItemID.BROKEN_TORVA_HELM, ItemID.TORVA_HELM, ItemID.TORVA_HELM_LEGACY, ItemID.BR_TORVA_HELM,
        // Torva platelegs
        ItemID.BROKEN_TORVA_LEGS, ItemID.TORVA_LEGS, ItemID.TORVA_LEGS_LEGACY, ItemID.BR_TORVA_LEGS,
        // Toxic blowpipe (empty)
        ItemID.TOXIC_BLOWPIPE,
        // Trident of the Seas (full)
        ItemID.TOTS,
        // Twinflame staff
        ItemID.TWINFLAME_STAFF,
        // Ultor ring
        ItemID.ULTOR_RING, ItemID.BR_ULTOR_RING,
        // Uncharged toxic trident
        ItemID.TOXIC_TOTS_UNCHARGED,
        // Uncharged toxic trident (e)
        ItemID.TOXIC_TOTS_I_UNCHARGED,
        // Uncharged trident (e)
        ItemID.TOTS_I_UNCHARGED,
        // Uncut zenyte
        ItemID.UNCUT_ZENYTE,
        // Venator bow (uncharged)
        ItemID.VENATOR_BOW_UNCHARGED,
        // Venator ring
        ItemID.VENATOR_RING,
        // Voidwaker
        ItemID.VOIDWAKER, ItemID.BR_VOIDWAKER,
        // Volatile Nightmare staff
        ItemID.NIGHTMARE_STAFF_VOLATILE, ItemID.BR_NIGHTMARE_STAFF_VOLATILE,
        // Zamorak godsword
        ItemID.ZGS,
        // Zamorakian hasta
        ItemID.ZAMORAK_HASTA,
        // Zaryte crossbow
        ItemID.ZARYTE_XBOW, ItemID.BR_ZARYTE_XBOW,
        // Zombie axe
        ItemID.ZOMBIE_AXE,
        // Zombie helmet
        ItemID.ZOMBIE_HELMET,
    };

    private MadeItems()
    {
    }
}
