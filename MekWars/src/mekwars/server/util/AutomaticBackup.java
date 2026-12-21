/*
 * MekWars - Copyright (C) 2004 
 * 
 * Original author - Nathan Morris (urgru@users.sourceforge.net)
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

/**
 * Automatice Backup class to allow the Server Operators to keep backups of
 * data files such as faction.dat planets.dat and the playerfiles.
 * 
 * @author Torren (Jason Tighe) 8.4.05 
 * 
 */

package mekwars.server.util;

import megamek.logging.MMLogger;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import mekwars.server.campaign.CampaignMain;

public class AutomaticBackup extends Thread{
    private static final MMLogger LOGGER = MMLogger.create(AutomaticBackup.class);



    String dateTime = "";
    String factionZipFileName = "";
    String planetZipFileName = "";
    String playerZipFileName = "";
    String dataZipFileName = "";
    String dateTimeFormat = "yyyy.MM.dd.HH.mm";
    FileOutputStream out;
    ZipOutputStream zipFile;
    long time;

    public AutomaticBackup(long time) {
        super("Automatic Backup");
        this.time = time;
    }
    

    public void run() {
    	
    	if ( this.time < 1)
    		return;
    	
        long backupHours = Long.parseLong(CampaignMain.cm.getConfig("AutomaticBackupHours")) * 3600000; //hour in ms
        long lastBackup = Long.parseLong(CampaignMain.cm.getConfig("LastAutomatedBackup"));
        
        if (lastBackup > time - backupHours )
            return;
        
        LOGGER.info("Archiving Started at "+time);
        CampaignMain.cm.setArchiving(true);
        
        SimpleDateFormat sDF = new SimpleDateFormat(dateTimeFormat);
        Date date = new Date(time);

        File folder = new File("./campaign/backup");
        
        if ( !folder.exists() )
            folder.mkdir();
        
        dateTime = sDF.format(date);
        
        factionZipFileName = "./campaign/backup/factions"+dateTime+".zip";
        planetZipFileName = "./campaign/backup/planets"+dateTime+".zip";
        playerZipFileName = "./campaign/backup/players"+dateTime+".zip";
        dataZipFileName = "./campaign/backup/data"+dateTime+".zip";
        
    	try{
        	out = new FileOutputStream(factionZipFileName);
        	zipFile = new ZipOutputStream(new BufferedOutputStream(out));
        	zipBackupFactions();
        	zipFile.close();
    	}
    	catch(Exception ex){
        	LOGGER.error("Unable to create factions zip file");
        	LOGGER.error("", ex);
    	}

    	try{
        	out = new FileOutputStream(planetZipFileName);
        	zipFile = new ZipOutputStream(new BufferedOutputStream(out));
        	zipBackupPlanets();
        	zipFile.close();
    	}
    	catch(Exception ex){
        	LOGGER.error("Unable to create planets zip file");
        	LOGGER.error("", ex);
    	}
        try{
	        out = new FileOutputStream(playerZipFileName);
	        zipFile = new ZipOutputStream(new BufferedOutputStream(out));
	        zipBackupPlayers();
	        zipFile.close();
        }
        catch(Exception ex){
            LOGGER.error("Unable to create player zip file");
            LOGGER.error("", ex);
        }

        try{
            out = new FileOutputStream(dataZipFileName);
            zipFile = new ZipOutputStream(new BufferedOutputStream(out));
            zipBackupData();
            zipFile.close();
        }
        catch(Exception ex){
            LOGGER.error("Unable to create data zip file");
            LOGGER.error("", ex);
        }
		CampaignMain.cm.getConfig().setProperty("LastAutomatedBackup",Long.toString(time));
		CampaignMain.dso.createConfig();
        CampaignMain.cm.setArchiving(false);
        LOGGER.info("Archiving Ended.");
    }
    
    /**
     * @author Torren (Jason Tighe)
     *
     * Backup the filename into a nice zip file.
     * 
     */
    
    public void zipBackupFactions(){
        File folder = new File("./campaign/factions");
        
        File[] files = folder.listFiles();

            for ( int i = 0; i < files.length; i++ ){
                try {
                    writeEntry(files[i], files[i].getName());
                }
                catch ( FileNotFoundException fnfe ){
                    LOGGER.error("Unable to backup faction file: "+files[i].getName());
                }
                catch (Exception ex){
                    LOGGER.error("Unable to backup faction files");
                    LOGGER.error("", ex);
                }
            }
        
    }

    public void zipBackupPlanets(){
        File folder = new File("./campaign/planets");
        
        File[] files = folder.listFiles();

        try {
            for ( int i = 0; i < files.length; i++ ){
                writeEntry(files[i], files[i].getName());
            }
        }
        catch (Exception ex){
            LOGGER.error("Unable to backup planet files");
            LOGGER.error("", ex);
        }
        
    }
    
    public void zipBackupPlayers(){
        File folder = new File("./campaign/players");
        
        File[] files = folder.listFiles();

        try {
	        for ( int i = 0; i < files.length; i++ ){
	            writeEntry(files[i], files[i].getName());
	        }
        }
        catch (Exception ex){
            LOGGER.error("Unable to backup player files");
            LOGGER.error("", ex);
        }
        
    }

    public void zipBackupData(){
    	zipBackupData("./data");
    }

    public void zipBackupData(String path){
        File folder = new File(path);
        
        File[] files = folder.listFiles();
        ZipEntry entry;
        
        try {
            for ( int i = 0; i < files.length; i++ ){
                if ( files[i].isDirectory() ){
                   	entry = new ZipEntry(files[i].getPath()+"/");
                    zipFile.putNextEntry(entry);
                	zipBackupData(files[i].getPath());
                    continue;
                }
                
                writeEntry(files[i], path+"/"+files[i].getName());
            }
        }
        catch (Exception ex){
            LOGGER.error("Unable to backup server data files: "+path);
            LOGGER.error("", ex);
        }

    }

    /**
     * Copies one file into the current zip as a new entry. The copy is
     * buffered: the old byte-at-a-time read/write took over an hour for the
     * server's ./data folder, and the tick holds the CampaignMain lock while
     * it runs, which stalls every player command and gets players dropped.
     */
    private void writeEntry(File file, String entryName) throws IOException {
        try (FileInputStream in = new FileInputStream(file)) {
            zipFile.putNextEntry(new ZipEntry(entryName));
            in.transferTo(zipFile);
            zipFile.closeEntry();
        }
    }
}