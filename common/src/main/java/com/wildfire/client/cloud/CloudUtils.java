/*
 * Wildfire's Female Gender Mod is a female gender mod created for Minecraft.
 * Copyright (C) 2023-present WildfireRomeo
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.wildfire.client.cloud;

import com.mojang.authlib.services.MinecraftServicesSessionService;
import com.wildfire.client.ClientHelper;
import com.wildfire.common.WildfireGender;
import net.minecraft.client.Minecraft;
import net.minecraft.util.TriState;

public final class CloudUtils {
    private CloudUtils() {
        throw new UnsupportedOperationException();
    }

    private static volatile TriState sessionTamperCheck = TriState.DEFAULT;
    private static final String EXPECTED_YGGDRASIL_BASE_URL = "https://sessionserver.mojang.com/session/minecraft/";

    static boolean hasTheSessionServiceBeenTamperedWith() {
        if(sessionTamperCheck == TriState.DEFAULT) {
            sessionTamperCheck = TriState.from(checkForSessionTampering());
        }

        return sessionTamperCheck == TriState.TRUE;
    }

    private static boolean checkForSessionTampering() {
        Minecraft client = Minecraft.getInstance();
        var sessionService = client.services().sessionService();

        // verify that the session service class is exactly what we expect
        // identity comparison is used here to ensure that this isn't fooled by a subclass like instanceof would be
        if(sessionService.getClass() != MinecraftServicesSessionService.class) {
            logSessionTamperWarning("Detected likely session service tampering; got {} instead of the expected Minecraft session service", sessionService.getClass());
            return true;
        } else {
            var yggdrasil = (MinecraftServicesSessionService) sessionService;
            // additionally verify for potential cracked client tampering here
            if(!EXPECTED_YGGDRASIL_BASE_URL.equals(ClientHelper.INSTANCE.getSessionUrl(yggdrasil))) {
                logSessionTamperWarning("Detected likely session service tampering; session service base URL is not the expected Mojang-provided value");
                return true;
            }
        }

        return false;
    }

    private static void logSessionTamperWarning(String message, Object... args) {
        WildfireGender.LOGGER.warn(message, args);
        WildfireGender.LOGGER.warn("Cloud sync will be unavailable for this session");
    }
}
