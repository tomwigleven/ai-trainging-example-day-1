package eu.openvalue.examples.cleancode.code;

public class OrderItem {

    public String n;  // name
    public double p;  // price
    public int q;     // quantity
    public String t;  // type: "physical" or "digital"

    public OrderItem(String n, double p, int q, String t) {
        this.n = n;
        this.p = p;
        this.q = q;
        this.t = t;
    }
}
