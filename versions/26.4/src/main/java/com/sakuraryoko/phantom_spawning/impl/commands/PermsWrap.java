/*
 * This file is part of the Phantom Spawning project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2025  Sakura Ryoko and contributors
 *
 * Phantom Spawning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Phantom Spawning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Phantom Spawning.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.sakuraryoko.phantom_spawning.impl.commands;

import java.util.function.Predicate;
import javax.annotation.Nonnull;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.impl.permission.FabricPermissionCommandCheck;

//#if MC >= 26.3
//#elseif MC >= 1.16.5
//$$ import me.lucko.fabric.api.permissions.v0.Permissions;
//#else
//#endif
//#if MC >= 1.21.11
//#endif

/**
 * (Lucko) Fabric Permissions API support only begins with MC 1.16.4+
 */
public class PermsWrap
{
	public static final String REGEX_ALLOWED = "[^a-z0-9:_./\\-]+";        // Identifier Safe

	// To be used while Permissions API is broken
	public static <T extends PermissionSetSupplier> PermissionProviderCheck<T> owner()
	{
		return Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS);
	}

	public static <T extends PermissionSetSupplier>PermissionProviderCheck<T> admin()
	{
		return Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS);
	}

	public static <T extends PermissionContextOwner> Predicate<T> check(@Nonnull String node, int level)
	{
		// See 'PermissionPredicates'
		PermissionLevel pl = PermissionLevel.byId(Math.clamp(level, 0, PermissionLevel.OWNERS.id()));
		var fallbackPermission = new Permission.HasCommandLevel(PermissionLevel.byId(Math.clamp(level, 0, PermissionLevel.OWNERS.id())));
		Identifier id = Identifier.parse(sanitizeNode(node));

		return new FabricPermissionCommandCheck<>(x ->
				                                          x.checkPermission(id, pl),
		                                          x ->
				                                          x instanceof PermissionSetSupplier supplier && supplier.permissions().hasPermission(fallbackPermission)
		);
	}

	public static String sanitizeNode(@Nonnull final String node)
	{
		return node.toLowerCase().replaceAll(REGEX_ALLOWED, "");
	}
}
