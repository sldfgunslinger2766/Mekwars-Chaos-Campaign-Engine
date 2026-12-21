/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This file is part of MekWars.
 *
 * MekWars is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License (GPL),
 * version 3 or (at your option) any later version,
 * as published by the Free Software Foundation.
 *
 * MekWars is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty
 * of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * A copy of the GPL should have been included with this project;
 * if not, see <https://www.gnu.org/licenses/>.
 *
 * MechWarrior, BattleMech, `Mech and AeroTech are registered trademarks
 * of The Topps Company, Inc. All Rights Reserved.
 *
 * Catalyst Game Labs and the Catalyst Game Labs logo are trademarks of
 * InMediaRes Productions, LLC.
 *
 * MechWarrior Copyright Microsoft Corporation. MekWars is not endorsed by
 * or affiliated with Microsoft.
 */

package mekwars.common.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

/**
 * The MekWars server's audit logs: moderator actions, IPs, private messages, black market,
 * results, games, ticks, player commands and one log per faction. They are kept apart from the program log
 * (logs/mekwars.log) because server admins read them as records rather than diagnostics.
 *
 * <p>All entries go to the logger {@value #LOGGER_NAME} with a marker naming the channel; the
 * MekWars mmconf/log4j2.xml routes each marker to its own file, logs/mekwars_&lt;channel&gt;.log
 * (for factions logs/mekwars_faction_&lt;name&gt;.log). This replaces the separate libpk log files
 * (modlog.0, iplog.0, ...).</p>
 */
public final class AuditLog {
    public static final String LOGGER_NAME = "mekwars.audit";
    private static final Logger LOGGER = LogManager.getLogger(LOGGER_NAME);

    private static final Marker MOD = MarkerManager.getMarker("mod");
    private static final Marker IP = MarkerManager.getMarker("ip");
    private static final Marker PM = MarkerManager.getMarker("pm");
    private static final Marker BLACK_MARKET = MarkerManager.getMarker("bm");
    private static final Marker RESULTS = MarkerManager.getMarker("results");
    private static final Marker GAME = MarkerManager.getMarker("game");
    private static final Marker TICK = MarkerManager.getMarker("tick");
    private static final Marker COMMAND = MarkerManager.getMarker("cmd");

    private AuditLog() {
    }

    /** Commands players send to the server, and the tick slices they run in (logs/mekwars_cmd.log). */
    public static void command(String message) {
        LOGGER.info(COMMAND, message);
    }

    public static void mod(String message) {
        LOGGER.info(MOD, message);
    }

    public static void mod(Throwable exception) {
        LOGGER.error(MOD, "", exception);
    }

    public static void ip(String message) {
        LOGGER.info(IP, message);
    }

    public static void ip(Throwable exception) {
        LOGGER.error(IP, "", exception);
    }

    public static void pm(String message) {
        LOGGER.info(PM, message);
    }

    public static void pm(Throwable exception) {
        LOGGER.error(PM, "", exception);
    }

    public static void blackMarket(String message) {
        LOGGER.info(BLACK_MARKET, message);
    }

    public static void blackMarket(Throwable exception) {
        LOGGER.error(BLACK_MARKET, "", exception);
    }

    public static void results(String message) {
        LOGGER.info(RESULTS, message);
    }

    public static void results(Throwable exception) {
        LOGGER.error(RESULTS, "", exception);
    }

    public static void game(String message) {
        LOGGER.info(GAME, message);
    }

    public static void game(Throwable exception) {
        LOGGER.error(GAME, "", exception);
    }

    public static void tick(String message) {
        LOGGER.info(TICK, message);
    }

    public static void tick(Throwable exception) {
        LOGGER.error(TICK, "", exception);
    }

    public static void faction(String factionName, String message) {
        LOGGER.info(factionMarker(factionName), message);
    }

    public static void faction(String factionName, Throwable exception) {
        LOGGER.error(factionMarker(factionName), "", exception);
    }

    /** Faction names may contain spaces and other characters that do not belong in file names. */
    static Marker factionMarker(String factionName) {
        String safe = (factionName == null) ? "unknown" : factionName.trim().replaceAll("[^A-Za-z0-9._-]+", "_");
        return MarkerManager.getMarker("faction_" + safe);
    }
}
