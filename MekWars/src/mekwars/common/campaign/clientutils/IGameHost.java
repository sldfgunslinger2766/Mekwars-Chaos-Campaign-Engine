/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; either version 2 of the License, or (at your option)
 * any later version.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License
 * for more details.
 */

package mekwars.common.campaign.clientutils;

import megamek.common.event.GameCFREvent;

public interface IGameHost {
	public void changeStatus(int newStatus);
    public boolean isAdmin();
    public boolean isMod();
    public String getUsername();
	void gameClientFeedbackRquest(GameCFREvent arg0);
}
