package newability.ground.ui.nd.map;

import fr.enac.sita.dragzoom.model.zoom.IDiffZoom;
import fr.enac.sita.visuradar.model.IBaseMap;
import fr.enac.sita.visuradar.model.IZone;
import javafx.beans.property.DoubleProperty;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

/**
 * Draws the static map outlines behind the navigation display.
 *
 * Connects the map to the ENAC differentiated zoom interface so map lines stay
 * readable when the user zooms in.
 */
public class BaseMapView extends Pane implements IDiffZoom {

    private static final double BASE_STROKE_WIDTH = 1.8;

    private final Group mapGroup;
    private final DoubleProperty globalScale;

    public BaseMapView(IBaseMap map) {
        this(map, null);
    }

    public BaseMapView(IBaseMap map, DoubleProperty globalScale) {
        this.globalScale = globalScale;
        this.mapGroup = new Group();
        getChildren().add(mapGroup);

        if (map == null) return;
        
        for (IZone zone : map.getZones()) {
            
            Polygon p = new Polygon();
            
            p.getPoints().addAll(zone.getVertexesXYArray());
            
            p.setFill(Color.TRANSPARENT);
            p.setStroke(Color.rgb(38, 173, 255, 0.90));
            
            mapGroup.getChildren().add(p);
            
        }

        updateDiffZoom();
    }

    @Override
    public void updateDiffZoom() {
        double scale = globalScale == null ? 1.0 : globalScale.get();
        if (scale <= 0.0) {
            return;
        }

        double correctedWidth = BASE_STROKE_WIDTH / scale;
        for (Node node : mapGroup.getChildren()) {
            if (node instanceof Polygon polygon) {
                polygon.setStrokeWidth(correctedWidth);
            }
        }
    }
}
