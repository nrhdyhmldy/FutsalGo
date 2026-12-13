public class DiskonMember implements Diskonable {
    @Override
    public int hitungDiskon(int subtotal) {
        return (int) (subtotal * 0.10);
    }
}