package mekwars.common.campaign.clientutils.protocol.commands;

import megamek.logging.MMLogger;
import java.util.StringTokenizer;

import mekwars.common.campaign.clientutils.protocol.IClient;

/**
 * AckSignon command
 */

public class AckSignonPCmd extends CProtCommand {
    private static final MMLogger LOGGER = MMLogger.create(AckSignonPCmd.class);


	public AckSignonPCmd(IClient mwclient) {
		super(mwclient);
		name = "ack_signon";
	}

	// execute command
	@Override
	public boolean execute(String input) {
		StringTokenizer ST = new StringTokenizer(input, delimiter);
		if (check(ST.nextToken()) && ST.hasMoreTokens()) {
			input = decompose(input);
			ST = new StringTokenizer(input, delimiter);
			client.setUsername(ST.nextToken());
			echo(input);
			if (client.isDedicated()) {
				
				try {Thread.sleep(5000);}
				catch (Exception ex) {LOGGER.error("", ex);}
				
				try {
					client.startHost(true,false,false);
				} catch (Exception ex) {
					LOGGER.error("AckSignonPCmd: Error attempting to start host on signon.");
					LOGGER.error("", ex);
				}
			}
			
			return true;
		}
		//else
		return false; 
	}

	// echo command in GUI
	@Override
	protected void echo(String input) {
		LOGGER.info("Signon acknowledged");
		LOGGER.error("Signon acknowledged");
	}

}