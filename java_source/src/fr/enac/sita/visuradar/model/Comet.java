package fr.enac.sita.visuradar.model;

public class Comet {

    private final Point p1;
    private final Point p2;
    private final Point p3;
    private final Point p4;
    private final Point p5;

    public Comet(double x, double y) {
        Point initialPoint = new Point(x, y);

        p1 = new Point(initialPoint);
        p2 = new Point(initialPoint);
        p3 = new Point(initialPoint);
        p4 = new Point(initialPoint);
        p5 = new Point(initialPoint);
    }

    public void addCoordinates(Point p) {
        p5.set(p4);
        p4.set(p3);
        p3.set(p2);
        p2.set(p1);
        p1.set(p);
    }

    public Point getP1() { return p1; }
    public Point getP2() { return p2; }
    public Point getP3() { return p3; }
    public Point getP4() { return p4; }
    public Point getP5() { return p5; }
}