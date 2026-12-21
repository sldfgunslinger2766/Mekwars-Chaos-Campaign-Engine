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

package mekwars.server.campaign.util.scheduler;

import org.quartz.JobExecutionContext;

/**
 * An interface describing a Quartz job which repeats after execution
 * @author Spork
 * @version 2016.10.10
 */
public interface MWRepeatingJob {
	public void reschedule(int frequency, int interval, JobExecutionContext context);
	
	public void rescheduleByContext(int seconds, JobExecutionContext context);
}
