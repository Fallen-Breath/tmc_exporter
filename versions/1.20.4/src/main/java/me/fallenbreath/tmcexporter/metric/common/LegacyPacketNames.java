/*
 * This file is part of the TMC Exporter project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2025  Fallen_Breath and contributors
 *
 * TMC Exporter is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * TMC Exporter is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with TMC Exporter.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.fallenbreath.tmcexporter.metric.common;

import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ClientboundGameProfilePacket;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.status.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import net.minecraft.network.protocol.status.ServerboundPingRequestPacket;
import net.minecraft.network.protocol.status.ServerboundStatusRequestPacket;

import java.util.HashMap;
import java.util.Map;

//#if MC >= 1.17
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
//#endif
//#if MC >= 1.19.3
import net.minecraft.network.protocol.configuration.ClientboundUpdateEnabledFeaturesPacket;
//#endif
//#if MC >= 1.19.4
import net.minecraft.network.protocol.BundleDelimiterPacket;
//#endif
//#if MC >= 1.20.2
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;
import net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
//#endif
//#if MC >= 1.20.3
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
//#endif

/**
 * mc >  1.20.4: subproject 1.21.4 (main project)
 * mc <= 1.20.4: subproject 1.20.4                 <--------
 * <p>
 * Uses the vanilla PacketType names where available.
 */
public final class LegacyPacketNames
{
	private static final Map<Class<?>, String> NAMES = new HashMap<>();

	static
	{
		registerHandshake();
		registerStatus();
		registerLogin();
		registerCommon();
		registerConfiguration();
		registerGameClientbound();
		registerGameServerbound();
	}

	private static void registerHandshake()
	{
		NAMES.put(ClientIntentionPacket.class, "minecraft:intention");
	}

	private static void registerStatus()
	{
		NAMES.put(ClientboundPongResponsePacket.class, "minecraft:pong_response");
		NAMES.put(ClientboundStatusResponsePacket.class, "minecraft:status_response");

		NAMES.put(ServerboundPingRequestPacket.class, "minecraft:ping_request");
		NAMES.put(ServerboundStatusRequestPacket.class, "minecraft:status_request");
	}

	private static void registerLogin()
	{
		NAMES.put(ClientboundCustomQueryPacket.class, "minecraft:custom_query");
		NAMES.put(ClientboundGameProfilePacket.class, "minecraft:game_profile");
		NAMES.put(ClientboundHelloPacket.class, "minecraft:hello");
		NAMES.put(ClientboundLoginCompressionPacket.class, "minecraft:login_compression");
		NAMES.put(ClientboundLoginDisconnectPacket.class, "minecraft:login_disconnect");

		NAMES.put(ServerboundCustomQueryAnswerPacket.class, "minecraft:custom_query_answer");
		NAMES.put(ServerboundHelloPacket.class, "minecraft:hello");
		NAMES.put(ServerboundKeyPacket.class, "minecraft:key");
		//#if MC >= 1.20.2
		NAMES.put(ServerboundLoginAcknowledgedPacket.class, "minecraft:login_acknowledged");
		//#endif
	}

	private static void registerCommon()
	{
		NAMES.put(ClientboundCustomPayloadPacket.class, "minecraft:custom_payload");
		NAMES.put(ClientboundDisconnectPacket.class, "minecraft:disconnect");
		NAMES.put(ClientboundKeepAlivePacket.class, "minecraft:keep_alive");
		//#if MC >= 1.17
		NAMES.put(ClientboundPingPacket.class, "minecraft:ping");
		//#endif
		//#if MC >= 1.20.3
		NAMES.put(ClientboundResourcePackPopPacket.class, "minecraft:resource_pack_pop");
		//#endif
		NAMES.put(ClientboundResourcePackPushPacket.class, "minecraft:resource_pack_push");
		NAMES.put(ClientboundUpdateTagsPacket.class, "minecraft:update_tags");

		NAMES.put(ServerboundClientInformationPacket.class, "minecraft:client_information");
		NAMES.put(ServerboundCustomPayloadPacket.class, "minecraft:custom_payload");
		NAMES.put(ServerboundKeepAlivePacket.class, "minecraft:keep_alive");
		//#if MC >= 1.17
		NAMES.put(ServerboundPongPacket.class, "minecraft:pong");
		//#endif
		NAMES.put(ServerboundResourcePackPacket.class, "minecraft:resource_pack");
	}

	private static void registerConfiguration()
	{
		//#if MC >= 1.20.2
		NAMES.put(ClientboundFinishConfigurationPacket.class, "minecraft:finish_configuration");
		NAMES.put(ClientboundRegistryDataPacket.class, "minecraft:registry_data");
		//#endif
		//#if MC >= 1.19.3
		NAMES.put(ClientboundUpdateEnabledFeaturesPacket.class, "minecraft:update_enabled_features");
		//#endif

		//#if MC >= 1.20.2
		NAMES.put(ServerboundFinishConfigurationPacket.class, "minecraft:finish_configuration");
		//#endif
	}

	private static void registerGameClientbound()
	{
		//#if MC >= 1.19.4
		NAMES.put(BundleDelimiterPacket.class, "minecraft:bundle_delimiter");
		//#endif
		NAMES.put(ClientboundAddEntityPacket.class, "minecraft:add_entity");
		NAMES.put(ClientboundAddExperienceOrbPacket.class, "minecraft:add_experience_orb");
		//#if MC < 1.16
		//$$ NAMES.put(ClientboundAddGlobalEntityPacket.class, "minecraft:add_global_entity");  // Exporter-defined name
		//#endif
		//#if MC < 1.19
		//$$ NAMES.put(ClientboundAddMobPacket.class, "minecraft:add_mob");  // Exporter-defined name
		//$$ NAMES.put(ClientboundAddPaintingPacket.class, "minecraft:add_painting");  // Exporter-defined name
		//#endif
		//#if MC < 1.20.2
		//$$ NAMES.put(ClientboundAddPlayerPacket.class, "minecraft:add_player");  // Exporter-defined name
		//#endif
		//#if MC >= 1.17 && MC < 1.19
		//$$ NAMES.put(ClientboundAddVibrationSignalPacket.class, "minecraft:add_vibration_signal");  // Exporter-defined name
		//#endif
		NAMES.put(ClientboundAnimatePacket.class, "minecraft:animate");
		NAMES.put(ClientboundAwardStatsPacket.class, "minecraft:award_stats");
		NAMES.put(ClientboundBlockChangedAckPacket.class, "minecraft:block_changed_ack");
		NAMES.put(ClientboundBlockDestructionPacket.class, "minecraft:block_destruction");
		NAMES.put(ClientboundBlockEntityDataPacket.class, "minecraft:block_entity_data");
		NAMES.put(ClientboundBlockEventPacket.class, "minecraft:block_event");
		NAMES.put(ClientboundBlockUpdatePacket.class, "minecraft:block_update");
		NAMES.put(ClientboundBossEventPacket.class, "minecraft:boss_event");
		NAMES.put(ClientboundChangeDifficultyPacket.class, "minecraft:change_difficulty");
		//#if MC < 1.19
		//$$ NAMES.put(ClientboundChatPacket.class, "minecraft:chat");  // Exporter-defined name
		//#endif
		//#if MC >= 1.20.2
		NAMES.put(ClientboundChunkBatchFinishedPacket.class, "minecraft:chunk_batch_finished");
		NAMES.put(ClientboundChunkBatchStartPacket.class, "minecraft:chunk_batch_start");
		//#endif
		//#if MC >= 1.19.4
		NAMES.put(ClientboundChunksBiomesPacket.class, "minecraft:chunks_biomes");
		//#endif
		//#if MC >= 1.17
		NAMES.put(ClientboundClearTitlesPacket.class, "minecraft:clear_titles");
		//#endif
		NAMES.put(ClientboundCommandSuggestionsPacket.class, "minecraft:command_suggestions");
		NAMES.put(ClientboundCommandsPacket.class, "minecraft:commands");
		//#if MC < 1.17
		//$$ NAMES.put(ClientboundContainerAckPacket.class, "minecraft:container_ack");  // Exporter-defined name
		//#endif
		NAMES.put(ClientboundContainerClosePacket.class, "minecraft:container_close");
		NAMES.put(ClientboundContainerSetContentPacket.class, "minecraft:container_set_content");
		NAMES.put(ClientboundContainerSetDataPacket.class, "minecraft:container_set_data");
		NAMES.put(ClientboundContainerSetSlotPacket.class, "minecraft:container_set_slot");
		NAMES.put(ClientboundCooldownPacket.class, "minecraft:cooldown");
		//#if MC >= 1.19.1
		NAMES.put(ClientboundCustomChatCompletionsPacket.class, "minecraft:custom_chat_completions");
		//#endif
		//#if MC < 1.19.3
		//$$ NAMES.put(ClientboundCustomSoundPacket.class, "minecraft:custom_sound");  // Exporter-defined name
		//#endif
		//#if MC >= 1.19.4
		NAMES.put(ClientboundDamageEventPacket.class, "minecraft:damage_event");
		//#endif
		//#if MC >= 1.19.1
		NAMES.put(ClientboundDeleteChatPacket.class, "minecraft:delete_chat");
		//#endif
		//#if MC >= 1.19.3
		NAMES.put(ClientboundDisguisedChatPacket.class, "minecraft:disguised_chat");
		//#endif
		NAMES.put(ClientboundEntityEventPacket.class, "minecraft:entity_event");
		NAMES.put(ClientboundExplodePacket.class, "minecraft:explode");
		NAMES.put(ClientboundForgetLevelChunkPacket.class, "minecraft:forget_level_chunk");
		NAMES.put(ClientboundGameEventPacket.class, "minecraft:game_event");
		NAMES.put(ClientboundHorseScreenOpenPacket.class, "minecraft:horse_screen_open");
		//#if MC >= 1.19.4
		NAMES.put(ClientboundHurtAnimationPacket.class, "minecraft:hurt_animation");
		//#endif
		//#if MC >= 1.17
		NAMES.put(ClientboundInitializeBorderPacket.class, "minecraft:initialize_border");
		//#endif
		//#if MC >= 1.18
		NAMES.put(ClientboundLevelChunkWithLightPacket.class, "minecraft:level_chunk_with_light");
		//#else
		//$$ NAMES.put(ClientboundLevelChunkPacket.class, "minecraft:level_chunk");  // Exporter-defined name
		//#endif
		NAMES.put(ClientboundLevelEventPacket.class, "minecraft:level_event");
		NAMES.put(ClientboundLevelParticlesPacket.class, "minecraft:level_particles");
		NAMES.put(ClientboundLightUpdatePacket.class, "minecraft:light_update");
		NAMES.put(ClientboundLoginPacket.class, "minecraft:login");
		NAMES.put(ClientboundMapItemDataPacket.class, "minecraft:map_item_data");
		NAMES.put(ClientboundMerchantOffersPacket.class, "minecraft:merchant_offers");
		//#if MC < 1.17
		//$$ NAMES.put(ClientboundMoveEntityPacket.class, "minecraft:move_entity");  // Exporter-defined name
		//#endif
		NAMES.put(ClientboundMoveEntityPacket.Pos.class, "minecraft:move_entity_pos");
		NAMES.put(ClientboundMoveEntityPacket.PosRot.class, "minecraft:move_entity_pos_rot");
		NAMES.put(ClientboundMoveEntityPacket.Rot.class, "minecraft:move_entity_rot");
		NAMES.put(ClientboundMoveVehiclePacket.class, "minecraft:move_vehicle");
		NAMES.put(ClientboundOpenBookPacket.class, "minecraft:open_book");
		NAMES.put(ClientboundOpenScreenPacket.class, "minecraft:open_screen");
		NAMES.put(ClientboundOpenSignEditorPacket.class, "minecraft:open_sign_editor");
		NAMES.put(ClientboundPlaceGhostRecipePacket.class, "minecraft:place_ghost_recipe");
		NAMES.put(ClientboundPlayerAbilitiesPacket.class, "minecraft:player_abilities");
		//#if MC >= 1.19
		NAMES.put(ClientboundPlayerChatPacket.class, "minecraft:player_chat");
		//#endif
		//#if MC >= 1.17
		NAMES.put(ClientboundPlayerCombatEndPacket.class, "minecraft:player_combat_end");
		NAMES.put(ClientboundPlayerCombatEnterPacket.class, "minecraft:player_combat_enter");
		NAMES.put(ClientboundPlayerCombatKillPacket.class, "minecraft:player_combat_kill");
		//#endif
		//#if MC < 1.17
		//$$ NAMES.put(ClientboundPlayerCombatPacket.class, "minecraft:player_combat");  // Exporter-defined name
		//#endif
		//#if MC >= 1.19.3
		NAMES.put(ClientboundPlayerInfoRemovePacket.class, "minecraft:player_info_remove");
		//#endif
		NAMES.put(ClientboundPlayerInfoUpdatePacket.class, "minecraft:player_info_update");
		NAMES.put(ClientboundPlayerLookAtPacket.class, "minecraft:player_look_at");
		NAMES.put(ClientboundPlayerPositionPacket.class, "minecraft:player_position");
		NAMES.put(ClientboundRecipePacket.class, "minecraft:recipe");
		NAMES.put(ClientboundRemoveEntitiesPacket.class, "minecraft:remove_entities");
		NAMES.put(ClientboundRemoveMobEffectPacket.class, "minecraft:remove_mob_effect");
		//#if MC >= 1.20.3
		NAMES.put(ClientboundResetScorePacket.class, "minecraft:reset_score");
		//#endif
		NAMES.put(ClientboundRespawnPacket.class, "minecraft:respawn");
		NAMES.put(ClientboundRotateHeadPacket.class, "minecraft:rotate_head");
		//#if MC >= 1.16.2
		NAMES.put(ClientboundSectionBlocksUpdatePacket.class, "minecraft:section_blocks_update");
		//#else
		//$$ NAMES.put(ClientboundChunkBlocksUpdatePacket.class, "minecraft:chunk_blocks_update");  // Exporter-defined name
		//#endif
		NAMES.put(ClientboundSelectAdvancementsTabPacket.class, "minecraft:select_advancements_tab");
		//#if MC >= 1.19
		NAMES.put(ClientboundServerDataPacket.class, "minecraft:server_data");
		//#endif
		//#if MC >= 1.17
		NAMES.put(ClientboundSetActionBarTextPacket.class, "minecraft:set_action_bar_text");
		NAMES.put(ClientboundSetBorderCenterPacket.class, "minecraft:set_border_center");
		NAMES.put(ClientboundSetBorderLerpSizePacket.class, "minecraft:set_border_lerp_size");
		//#endif
		//#if MC < 1.17
		//$$ NAMES.put(ClientboundSetBorderPacket.class, "minecraft:set_border");  // Exporter-defined name
		//#endif
		//#if MC >= 1.17
		NAMES.put(ClientboundSetBorderSizePacket.class, "minecraft:set_border_size");
		NAMES.put(ClientboundSetBorderWarningDelayPacket.class, "minecraft:set_border_warning_delay");
		NAMES.put(ClientboundSetBorderWarningDistancePacket.class, "minecraft:set_border_warning_distance");
		//#endif
		NAMES.put(ClientboundSetCameraPacket.class, "minecraft:set_camera");
		NAMES.put(ClientboundSetCarriedItemPacket.class, "minecraft:set_carried_item");
		NAMES.put(ClientboundSetChunkCacheCenterPacket.class, "minecraft:set_chunk_cache_center");
		NAMES.put(ClientboundSetChunkCacheRadiusPacket.class, "minecraft:set_chunk_cache_radius");
		NAMES.put(ClientboundSetDefaultSpawnPositionPacket.class, "minecraft:set_default_spawn_position");
		NAMES.put(ClientboundSetDisplayObjectivePacket.class, "minecraft:set_display_objective");
		NAMES.put(ClientboundSetEntityDataPacket.class, "minecraft:set_entity_data");
		NAMES.put(ClientboundSetEntityLinkPacket.class, "minecraft:set_entity_link");
		NAMES.put(ClientboundSetEntityMotionPacket.class, "minecraft:set_entity_motion");
		NAMES.put(ClientboundSetEquipmentPacket.class, "minecraft:set_equipment");
		NAMES.put(ClientboundSetExperiencePacket.class, "minecraft:set_experience");
		NAMES.put(ClientboundSetHealthPacket.class, "minecraft:set_health");
		NAMES.put(ClientboundSetObjectivePacket.class, "minecraft:set_objective");
		NAMES.put(ClientboundSetPassengersPacket.class, "minecraft:set_passengers");
		NAMES.put(ClientboundSetPlayerTeamPacket.class, "minecraft:set_player_team");
		NAMES.put(ClientboundSetScorePacket.class, "minecraft:set_score");
		//#if MC >= 1.18
		NAMES.put(ClientboundSetSimulationDistancePacket.class, "minecraft:set_simulation_distance");
		//#endif
		//#if MC >= 1.17
		NAMES.put(ClientboundSetSubtitleTextPacket.class, "minecraft:set_subtitle_text");
		//#endif
		NAMES.put(ClientboundSetTimePacket.class, "minecraft:set_time");
		//#if MC >= 1.17
		NAMES.put(ClientboundSetTitleTextPacket.class, "minecraft:set_title_text");
		NAMES.put(ClientboundSetTitlesAnimationPacket.class, "minecraft:set_titles_animation");
		//#endif
		//#if MC < 1.17
		//$$ NAMES.put(ClientboundSetTitlesPacket.class, "minecraft:set_titles");  // Exporter-defined name
		//#endif
		NAMES.put(ClientboundSoundEntityPacket.class, "minecraft:sound_entity");
		NAMES.put(ClientboundSoundPacket.class, "minecraft:sound");
		//#if MC >= 1.20.2
		NAMES.put(ClientboundStartConfigurationPacket.class, "minecraft:start_configuration");
		//#endif
		NAMES.put(ClientboundStopSoundPacket.class, "minecraft:stop_sound");
		//#if MC >= 1.19
		NAMES.put(ClientboundSystemChatPacket.class, "minecraft:system_chat");
		//#endif
		NAMES.put(ClientboundTabListPacket.class, "minecraft:tab_list");
		NAMES.put(ClientboundTagQueryPacket.class, "minecraft:tag_query");
		NAMES.put(ClientboundTakeItemEntityPacket.class, "minecraft:take_item_entity");
		NAMES.put(ClientboundTeleportEntityPacket.class, "minecraft:teleport_entity");
		//#if MC >= 1.20.3
		NAMES.put(ClientboundTickingStatePacket.class, "minecraft:ticking_state");
		NAMES.put(ClientboundTickingStepPacket.class, "minecraft:ticking_step");
		//#endif
		NAMES.put(ClientboundUpdateAdvancementsPacket.class, "minecraft:update_advancements");
		NAMES.put(ClientboundUpdateAttributesPacket.class, "minecraft:update_attributes");
		NAMES.put(ClientboundUpdateMobEffectPacket.class, "minecraft:update_mob_effect");
		NAMES.put(ClientboundUpdateRecipesPacket.class, "minecraft:update_recipes");
	}

	private static void registerGameServerbound()
	{
		NAMES.put(ServerboundAcceptTeleportationPacket.class, "minecraft:accept_teleportation");
		NAMES.put(ServerboundBlockEntityTagQuery.class, "minecraft:block_entity_tag_query");
		NAMES.put(ServerboundChangeDifficultyPacket.class, "minecraft:change_difficulty");
		//#if MC >= 1.19.1
		NAMES.put(ServerboundChatAckPacket.class, "minecraft:chat_ack");
		//#endif
		//#if MC >= 1.19
		NAMES.put(ServerboundChatCommandPacket.class, "minecraft:chat_command");
		//#endif
		NAMES.put(ServerboundChatPacket.class, "minecraft:chat");
		//#if MC >= 1.19.3
		NAMES.put(ServerboundChatSessionUpdatePacket.class, "minecraft:chat_session_update");
		//#endif
		//#if MC >= 1.20.2
		NAMES.put(ServerboundChunkBatchReceivedPacket.class, "minecraft:chunk_batch_received");
		//#endif
		NAMES.put(ServerboundClientCommandPacket.class, "minecraft:client_command");
		NAMES.put(ServerboundCommandSuggestionPacket.class, "minecraft:command_suggestion");
		//#if MC >= 1.20.2
		NAMES.put(ServerboundConfigurationAcknowledgedPacket.class, "minecraft:configuration_acknowledged");
		//#endif
		//#if MC < 1.17
		//$$ NAMES.put(ServerboundContainerAckPacket.class, "minecraft:container_ack");  // Exporter-defined name
		//#endif
		NAMES.put(ServerboundContainerButtonClickPacket.class, "minecraft:container_button_click");
		NAMES.put(ServerboundContainerClickPacket.class, "minecraft:container_click");
		NAMES.put(ServerboundContainerClosePacket.class, "minecraft:container_close");
		//#if MC >= 1.20.3
		NAMES.put(ServerboundContainerSlotStateChangedPacket.class, "minecraft:container_slot_state_changed");
		//#endif
		NAMES.put(ServerboundEditBookPacket.class, "minecraft:edit_book");
		NAMES.put(ServerboundEntityTagQuery.class, "minecraft:entity_tag_query");
		NAMES.put(ServerboundInteractPacket.class, "minecraft:interact");
		//#if MC >= 1.16
		NAMES.put(ServerboundJigsawGeneratePacket.class, "minecraft:jigsaw_generate");
		//#endif
		NAMES.put(ServerboundLockDifficultyPacket.class, "minecraft:lock_difficulty");
		NAMES.put(ServerboundMovePlayerPacket.Pos.class, "minecraft:move_player_pos");
		NAMES.put(ServerboundMovePlayerPacket.PosRot.class, "minecraft:move_player_pos_rot");
		NAMES.put(ServerboundMovePlayerPacket.Rot.class, "minecraft:move_player_rot");
		//#if MC >= 1.17
		NAMES.put(ServerboundMovePlayerPacket.StatusOnly.class, "minecraft:move_player_status_only");
		//#else
		//$$ NAMES.put(ServerboundMovePlayerPacket.class, "minecraft:move_player_status_only");
		//#endif
		NAMES.put(ServerboundMoveVehiclePacket.class, "minecraft:move_vehicle");
		NAMES.put(ServerboundPaddleBoatPacket.class, "minecraft:paddle_boat");
		NAMES.put(ServerboundPickItemPacket.class, "minecraft:pick_item");
		NAMES.put(ServerboundPlaceRecipePacket.class, "minecraft:place_recipe");
		NAMES.put(ServerboundPlayerAbilitiesPacket.class, "minecraft:player_abilities");
		NAMES.put(ServerboundPlayerActionPacket.class, "minecraft:player_action");
		NAMES.put(ServerboundPlayerCommandPacket.class, "minecraft:player_command");
		NAMES.put(ServerboundPlayerInputPacket.class, "minecraft:player_input");
		//#if MC >= 1.16.2
		NAMES.put(ServerboundRecipeBookChangeSettingsPacket.class, "minecraft:recipe_book_change_settings");
		NAMES.put(ServerboundRecipeBookSeenRecipePacket.class, "minecraft:recipe_book_seen_recipe");
		//#else
		//$$ NAMES.put(ServerboundRecipeBookUpdatePacket.class, "minecraft:recipe_book_update");  // Exporter-defined name
		//#endif
		NAMES.put(ServerboundRenameItemPacket.class, "minecraft:rename_item");
		NAMES.put(ServerboundSeenAdvancementsPacket.class, "minecraft:seen_advancements");
		NAMES.put(ServerboundSelectTradePacket.class, "minecraft:select_trade");
		NAMES.put(ServerboundSetBeaconPacket.class, "minecraft:set_beacon");
		NAMES.put(ServerboundSetCarriedItemPacket.class, "minecraft:set_carried_item");
		NAMES.put(ServerboundSetCommandBlockPacket.class, "minecraft:set_command_block");
		NAMES.put(ServerboundSetCommandMinecartPacket.class, "minecraft:set_command_minecart");
		NAMES.put(ServerboundSetCreativeModeSlotPacket.class, "minecraft:set_creative_mode_slot");
		NAMES.put(ServerboundSetJigsawBlockPacket.class, "minecraft:set_jigsaw_block");
		NAMES.put(ServerboundSetStructureBlockPacket.class, "minecraft:set_structure_block");
		NAMES.put(ServerboundSignUpdatePacket.class, "minecraft:sign_update");
		NAMES.put(ServerboundSwingPacket.class, "minecraft:swing");
		NAMES.put(ServerboundTeleportToEntityPacket.class, "minecraft:teleport_to_entity");
		NAMES.put(ServerboundUseItemOnPacket.class, "minecraft:use_item_on");
		NAMES.put(ServerboundUseItemPacket.class, "minecraft:use_item");
	}

	private LegacyPacketNames()
	{
	}

	public static String get(Class<?> packetClass)
	{
		String name = NAMES.get(packetClass);
		return name != null ? name : packetClass.getName();
	}
}
