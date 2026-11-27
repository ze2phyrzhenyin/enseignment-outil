package fr.enac.sita.visuradar.model;

/**
 * Interface specifying the information available on a beacon.
 */
public interface IBeacon extends IPoint {

    /**
     * Get the beacon code (name), for example "TOU" or "AMOLO".
     */
    public String getCode();

    /**
     * Get the beacon type: "published" or "unpublished".
     */
    public String getType();
}