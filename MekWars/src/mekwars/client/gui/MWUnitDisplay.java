package mekwars.client.gui;

import mekwars.client.FakePlayer;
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
        		Player p = new FakePlayer(client.getUsername(), client.getUser(client.getUsername()).getName());
        		p.setTeam(0);
        		theEntity.setOwner(p);
        	}
        	theEntity.setGame(client.getGame());
        }

        
        super.displayEntity(theEntity);
	}
}
