package fr.enac.sita.visuradar.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Airspace {

    private final Map<String, IBeacon> beaconsByNameMap;
    private final Map<String, ISector> sectorsByNameMap;

    /**
     * Default constructor
     */
    public Airspace() {
        this.beaconsByNameMap = new HashMap<>();
        this.sectorsByNameMap = new HashMap<>();
    }

    /**
     * Constructor that builds the associative arrays
     * from a CartographyManager
     */
    public Airspace(ICartographyManager cartographyManager) {

        this.beaconsByNameMap = new HashMap<>();
        this.sectorsByNameMap = new HashMap<>();

        // Load beacons
        for (IBeacon beacon : cartographyManager.loadBeacons()) {
            beaconsByNameMap.put(beacon.getCode(), beacon);
        }

        // Load sectors
        for (ISector sector : cartographyManager.loadSectors()) {
            sectorsByNameMap.put(sector.getName(), sector);
        }
    }

    public Boolean containsSector(String name) {
        return sectorsByNameMap.containsKey(name);
    }

    public Boolean containsBeacon(String name) {
        return beaconsByNameMap.containsKey(name);
    }

    public Map<String, ISector> getSectorsByNameMap() {
        return sectorsByNameMap;
    }

    public Map<String, IBeacon> getBeaconsByNameMap() {
        return beaconsByNameMap;
    }

    /**
     * Return all beacons of type "published"
     */
    public List<IBeacon> getPublishedBeacons() {

        List<IBeacon> result = new ArrayList<>();

        for (IBeacon beacon : beaconsByNameMap.values()) {
            if ("published".equals(beacon.getType())) {
                result.add(beacon);
            }
        }

        return result;
    }
}