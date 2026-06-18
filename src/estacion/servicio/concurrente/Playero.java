package estacion.servicio.concurrente;

public class Playero extends Thread{
	private final int id;
    private final EstacionServicio estacion;
    private final EstacionView vista;

    public Playero(int id, EstacionServicio estacion, EstacionView vista) {
        this.id = id;
        this.estacion = estacion;
        this.vista = vista;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                // Consume: espera un auto de la cola
                Auto auto = estacion.consumirAuto(id);
                
                if (vista != null) vista.setEstadoPlayero(id, "Asignando surtidor...", 0);

                // Adquiere el surtidor para el auto
                estacion.adquirirSurtidor(id, auto.getIdAuto());

                // Simulacion grafica de carga progresiva (Barra de progreso incrementando)
                long tiempoTotalCarga = 1500 + (long) (Math.random() * 2000);
                long pasos = 10;
                long tiempoPorPaso = tiempoTotalCarga / pasos;

                System.out.println("[Playero " + id + "] Cargando al [Auto " + auto.getIdAuto() + "]");
                
                for (int i = 1; i <= pasos; i++) {
                    Thread.sleep(tiempoPorPaso);
                    int porcentaje = i * 10;
                    if (vista != null) {
                        vista.setEstadoPlayero(id, "Cargando Auto " + auto.getIdAuto() + " (" + porcentaje + "%)", porcentaje);
                    }
                }

                // Libera recursos
                estacion.liberarSurtidor(id, auto.getIdAuto());
                System.out.println("[Auto " + auto.getIdAuto() + "] Carga lista. Se retira.");
                
                // Vuelve al estado base
                if (vista != null) vista.setEstadoPlayero(id, "Libre", 0);
            }
        } catch (InterruptedException e) {
            System.out.println("[Playero " + id + "] Termino su jornada laboral.");
        }
    }
}
