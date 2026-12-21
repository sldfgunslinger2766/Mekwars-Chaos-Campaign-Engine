/*
 * MekWars - Copyright (C) 2004 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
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

package mekwars.common;

import java.io.IOException;

import mekwars.common.util.BinReader;
import mekwars.common.util.BinWriter;



/**
 * Implementing this interface allows the object to be serialized with only
 * mutable fields. Mutable fields are those which change often and thus 
 * required to be transferred between Server and Client a lot.
 * 
 * Since it could be impossible to decide which data to be transfered (when 
 * encoding) or what object instance should be created (decoding), a data
 * provider is given as argument to retrieve necessary cross references. 
 * 
 * @author Imi (immanuel.scholz@gmx.de)
 */
public interface MutableSerializable {
    /**
     * Encode all mutable fields into the stream. Use as few bits as possible.
     */
    public void encodeMutableFields(BinWriter out,
            CampaignData dataProvider) throws IOException;

    /**
     * Decode all mutable fields from the stream.
     */
    public void decodeMutableFields(BinReader in,
            CampaignData dataProvider) throws IOException;
}
