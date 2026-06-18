package estacion.servicio.concurrente;

public class Auto extends Thread {
	private final int id;
    private final EstacionServicio estacion;

    public Auto(int id, EstacionServicio estacion) {
        this.id = id;
        this.estacion = estacion;
    }

    public int getIdAuto() {
        return id;
    }

    @Override
    public void run() {
        try {
            // Simula el tiempo de viaje hacia la estacion
            Thread.sleep((long) (Math.random() * 2000));
            System.out.println("[Auto " + id + "] Llegando a la zona de la estacion.");
            
            // Produce: se mete en la cola de la estacion
            estacion.producirAuto(this);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Auto " + id + "] Interrumpido.");
        }
    }
}
