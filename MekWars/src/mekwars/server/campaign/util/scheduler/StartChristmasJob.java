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

package mekwars.server.campaign.util.scheduler;

import megamek.logging.MMLogger;
import static org.quartz.JobBuilder.newJob;
import static org.quartz.TriggerBuilder.newTrigger;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.quartz.Job;
import org.quartz.JobDetail;
import org.quartz.JobExecutionContext;
import org.quartz.Trigger;
import org.quartz.TriggerKey;

import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.util.ChristmasHandler;

/**
 * Starts the Christmas season
 * 
 * @author Spork
 * @version 2016.10.26
 */
public class StartChristmasJob implements Job {
    private static final MMLogger LOGGER = MMLogger.create(StartChristmasJob.class);

	public StartChristmasJob() {
	}
	
	@Override
	public void execute(JobExecutionContext context)
		{
		LOGGER.debug("Starting Christmas");
		ChristmasHandler.getInstance().startChristmas();
	}
	
	/**
	 * Get the StartChristmasJob into the scheduler
	 */
	public static void submit() {
		JobDetail job = newJob(StartChristmasJob.class)
				.withIdentity("StartChristmas", "ChristmasGroup")
				.build();
		
		String startDateString = CampaignMain.cm.getConfig("Christmas_StartDate");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		Date date = new Date();
		try {
			date = sdf.parse(startDateString);
		} catch (ParseException e) {
			LOGGER.error("", e);
		}
		
		boolean inThePast = false;
		if(date.before(new Date())) {
			inThePast = true;
		}
		Trigger trigger = null;
		if (inThePast) {
			trigger = newTrigger()
					.withIdentity("StartChristmasTrigger", "ChristmasGroup")
					.startNow()
					.build();
		} else {		
			trigger = newTrigger()
				.withIdentity("StartChristmasTrigger", "ChristmasGroup")
				.startAt(date)
				.build();
		}
        MWScheduler.getInstance().scheduleJob(job, trigger);
	}
	
	/**
	 * A method to stop execution of this job and remove it from the scheduler.  Called when rescheduling Christmas.
	 */
	public static void stop() {
		TriggerKey key = new TriggerKey("StartChristmasTrigger", "ChristmasGroup");
		MWScheduler.getInstance().unscheduleJob(key);
	}
}
