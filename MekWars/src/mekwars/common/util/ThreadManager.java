/*
 * MekWars - Copyright (C) 2007 
 * 
 * Original author - Torren (torren@users.sourceforge.net)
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

/*
 * Created on 10.30.2007
 *   
 */

package mekwars.common.util;

import megamek.logging.MMLogger;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadManager{
    private static final MMLogger LOGGER = MMLogger.create(ThreadManager.class);

	
	private static ThreadManager instance = new ThreadManager();
	
	private ExecutorService executor;
	
	protected ThreadManager(){
		executor = Executors.newCachedThreadPool();
	}
	
	public static ThreadManager getInstance(){
		return instance;
	}
	
	public void runInThreadFromPool(Thread runnable){
		try{
			executor.execute(runnable);
		}catch(Exception ex ){
			LOGGER.error("", ex);
		}
	}
	
	
	public void shutdown(){
		executor.shutdown();
	}
}