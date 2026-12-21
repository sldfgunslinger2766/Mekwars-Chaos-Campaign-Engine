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

package mekwars.server.util;

import megamek.logging.MMLogger;
import java.io.IOException;
import java.util.Enumeration;
import java.util.StringJoiner;

import megamek.common.options.IOption;
import megamek.common.options.IOptionGroup;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SUnit;

//@Salient this is a wrapper class for MM's QuirksHandler
public class QuirkHandler 
{
    private static final MMLogger LOGGER = MMLogger.create(QuirkHandler.class);

	private static QuirkHandler handler;
	
	protected QuirkHandler() throws IOException
	{
		// MegaMek 0.51 stores canon quirks in the unit files themselves, so there is no
		// separate quirks list to initialise any more.
		
	}
	
	public static QuirkHandler getInstance() 
	{
		if (handler == null) 
		{
			try 
			{
				handler = new QuirkHandler();
			} 
			catch (IOException e) 
			{
				LOGGER.error("", e);
			}
		}
		return handler;
	}
		
	public void setQuirks(SUnit unit)
	{
		if(CampaignMain.cm.getBooleanConfig("EnableQuirks"))
		{
			// Quirks are loaded with the entity from its unit file (MegaMek 0.51+).
			LOGGER.debug(unit.getModelName() +" "+ unit.getId() +" Quirks: " + returnQuirkList(unit));			
		}
	}
	
	/**
	 * @param unit
	 * @return quirksList
	 */
	public String returnHtmlQuirkList(SUnit unit) 
	{
		StringJoiner quirksList = new StringJoiner("<br>*");
       
        for (Enumeration<IOptionGroup> optionGroups = unit.getEntity().getQuirks().getGroups(); optionGroups.hasMoreElements();) 
        {
          IOptionGroup group = optionGroups.nextElement();
          if (unit.getEntity().getQuirks().count(group.getKey()) > 0) 
          {
            for (Enumeration<IOption> options = group.getOptions(); options.hasMoreElements();) 
            {
              IOption option = options.nextElement();
              if (option != null && option.booleanValue()) 
              {
                quirksList.add(option.getDisplayableNameWithValue());
              }
            }
          }
        }
        
        if(StringUtil.isNullOrEmpty(quirksList.toString()))
        {
        	quirksList.add("None");
        }
        
		return quirksList.toString();
	}
	
	/**
	 * @param unit
	 * @return quirksList
	 */
	public String returnQuirkList(SUnit unit) 
	{
		StringJoiner quirksList = new StringJoiner("&");
        
        for (Enumeration<IOptionGroup> optionGroups = unit.getEntity().getQuirks().getGroups(); optionGroups.hasMoreElements();) 
        {
          IOptionGroup group = optionGroups.nextElement();
          if (unit.getEntity().getQuirks().count(group.getKey()) > 0) 
          {
            for (Enumeration<IOption> options = group.getOptions(); options.hasMoreElements();) 
            {
              IOption option = options.nextElement();
              if (option != null && option.booleanValue()) 
              {
                quirksList.add(option.getName());
              }
            }
          }
        }
        
        if(StringUtil.isNullOrEmpty(quirksList.toString()))
        {
        	quirksList.add("None");
        }
        
		return quirksList.toString();
	}
	
	/**
	 * @param unit
	 * @return quirksList
	 */
	public String returnQuirkSave(SUnit unit) 
	{
		if(CampaignMain.cm.getBooleanConfig("EnableQuirks"))
		{
		StringJoiner quirksList = new StringJoiner("!");
		quirksList.add(returnHtmlQuirkList(unit));
		quirksList.add(returnQuirkList(unit));
		
		LOGGER.debug(unit.getVerboseModelName() + ": " +quirksList.toString());
		
		return quirksList.toString(); // if a unit has no quirks, it will return a "!"
		}
		
		return " ";
	}
	
    public boolean hasQuirks(SUnit unit)
    {      
        for (Enumeration<IOptionGroup> optionGroups = unit.getEntity().getQuirks().getGroups(); optionGroups.hasMoreElements();) 
        {
          IOptionGroup group = optionGroups.nextElement();
          if (unit.getEntity().getQuirks().count(group.getKey()) > 0) 
          {
            for (Enumeration<IOption> options = group.getOptions(); options.hasMoreElements();) 
            {
              IOption option = options.nextElement();
              if (option != null && option.booleanValue()) 
              {
                return true;
              }
            }
          }
        }
		return false;
    }
    

	
}

