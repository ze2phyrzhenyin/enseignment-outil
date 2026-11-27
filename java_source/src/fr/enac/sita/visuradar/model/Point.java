package fr.enac.sita.visuradar.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class Point implements IPoint {

    private final SimpleDoubleProperty x;
    private final SimpleDoubleProperty y;

    // constructor Point(double, double)
    public Point(double x, double y) {
        this.x = new SimpleDoubleProperty(x);
        this.y = new SimpleDoubleProperty(y);
    }

    // constructor Point(IPoint)  (copy values, not reference)
    public Point(IPoint p) {
        this.x = new SimpleDoubleProperty(p.getX());
        this.y = new SimpleDoubleProperty(p.getY());
    }

    @Override
    public DoubleProperty xProperty() {
        return x;
    }

    @Override
    public DoubleProperty yProperty() {
        return y;
    }

    @Override
    public Double getX() {
        return x.get();
    }

    @Override
    public Double getY() {
        return y.get();
    }

    @Override
    public void setX(double x) {
        this.x.set(x);
    }

    @Override
    public void setY(double y) {
        this.y.set(y);
    }

    @Override
    public void set(IPoint p) {
        this.setX(p.getX());
        this.setY(p.getY());
    }

    @Override
    public String toString() {
        return "(" + getX() + ", " + getY() + ")";
    }
}