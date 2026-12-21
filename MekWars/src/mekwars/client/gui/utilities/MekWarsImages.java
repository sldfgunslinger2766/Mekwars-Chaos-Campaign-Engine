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

package mekwars.client.gui.utilities;

import java.awt.Image;

import megamek.client.ui.tileset.MMStaticDirectoryManager;
import megamek.client.ui.tileset.MekTileset;
import megamek.common.Configuration;
import megamek.common.units.Entity;
import megamek.common.util.ImageUtil;
import megamek.common.util.fileUtils.MegaMekFile;

/**
 * Unit and hex images through MegaMek's image loading, so that they come out of MegaMek's image
 * atlases (data/images/imgFileAtlasMap.yml) like in MegaMek itself. Reading these files directly
 * from data/images/units or data/images/hexes does not work in a distribution, because the
 * atlased loose images are removed.
 */
public final class MekWarsImages {

    private MekWarsImages() {
    }

    /**
     * @return the unit's image from MegaMek's shared unit tileset (mekset.txt), or MegaMek's
     *       placeholder image if the tileset cannot be loaded
     */
    public static Image unitImage(Entity entity) {
        MekTileset tileset = MMStaticDirectoryManager.getMekTileset();
        Image image = (tileset == null) ? null : tileset.imageFor(entity, -1);
        return (image == null) ? ImageUtil.failStandardImage() : image;
    }

    /**
     * @param relativePath path below MegaMek's hex image folder, for example "boring/beige_plains_0.gif"
     * @return the hex image (atlas-aware), or MegaMek's placeholder image if it cannot be loaded
     */
    public static Image hexImage(String relativePath) {
        return ImageUtil.loadImageFromFile(new MegaMekFile(Configuration.hexesDir(), relativePath).toString());
    }
}
