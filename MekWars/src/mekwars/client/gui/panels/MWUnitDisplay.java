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

package mekwars.client.gui.panels;

import mekwars.client.MWClient;
import megamek.client.ui.clientGUI.ClientGUI;
import megamek.client.ui.dialogs.unitDisplay.UnitDisplayPanel;
import megamek.client.ui.util.MegaMekController;
import megamek.common.units.Entity;
import megamek.common.Player;
import jakarta.annotation.Nullable;

public class MWUnitDisplay extends UnitDisplayPanel {
	MWClient client;
	
	public MWUnitDisplay(@Nullable ClientGUI clientgui, MWClient client) {
		super(clientgui);
		this.client = client;
	}
	
	public MWUnitDisplay(@Nullable ClientGUI clientgui,
            @Nullable MegaMekController controller, MWClient client) {
		super(clientgui, controller);
		this.client = client;
	}
	
	public MWUnitDisplay(MWClient client) {
		super(null);
		this.client = client;
	}
	
	public void setClient(MWClient client) {
		this.client = client;
	}
	
	public void displayEntity(Entity theEntity) {
        if(theEntity.getGame() == null) {
        	if(client.getGame().getNoOfPlayers() == 0) {
        		Player p = new Player(0, client.getUsername());
        		p.setTeam(0);
        		theEntity.setOwner(p);
        	}
        	theEntity.setGame((megamek.common.game.Game) client.getGame());
        }

        
        super.displayEntity(theEntity);
	}
}
