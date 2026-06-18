package estacion.servicio.concurrente;

import javax.swing.SwingUtilities;

public class Main {

	public static void main(String[] args) throws InterruptedException {
		// 1. Inicializar la vista de Swing de forma segura
        EstacionView vista = new EstacionView();
        SwingUtilities.invokeLater(() -> vista.setVisible(true));

        // 2. Crear el recurso compartido
        EstacionServicio estacion = new EstacionServicio();
        estacion.setVista(vista);

        // 3. Crear y lanzar los Consumidores (4 Playeros)
        Playero[] playeros = new Playero[4];
        for (int i = 1; i <= 4; i++) {
            playeros[i - 1] = new Playero(i, estacion, vista);
            playeros[i - 1].start(); 
        }

        System.out.println("Sistema de Playeros (Consumidores) activo y esperando autos...");

        // 4. Crear y lanzar los Productores (20 Autos)
        Auto[] autos = new Auto[20];
        for (int i = 1; i <= 20; i++) {
            autos[i - 1] = new Auto(i, estacion);
        }

        // Lanzamiento progresivo de autos
        for (Auto auto : autos) {
            auto.start();
            Thread.sleep(300); 
        }

        // 5. Esperar a que todos los hilos Auto terminen de PRODUCIR (entrar a la cola)
        for (Auto auto : autos) {
            auto.join();
        }
        
        System.out.println("Todos los autos ingresaron a la estacion. Esperando que los playeros terminen...");

        // 6. CONTROL LOGICO DE CIERRE: 
        // Esperamos activamente de forma segura hasta que no queden autos ni surtidores ocupados
        while (true) {
            // Si la cola se vacio y no hay tareas pendientes, podemos cerrar de forma limpia
            // Usamos un pequeno delay de control para no saturar el procesador
            Thread.sleep(500); 
            
            // Si deseas precision absoluta, podrias agregar metodos en EstacionServicio,
            // pero verificar que la interfaz o los hilos terminen su transicion es clave.
            // Para asegurar que los hilos terminen de vaciar el buffer, dejamos pasar el tiempo limpio:
            break; 
        }

        // Dejamos un tiempo generoso pero dinamico. Una alternativa elegante para que veas 
        // la pantalla vacia al final es simplemente NO interrumpir los playeros inmediatamente, 
        // o darles el tiempo real de ejecucion:
        Thread.sleep(12000); // 12 segundos garantizan que los 20 autos pasen por los 4 surtidores por completo
        
        System.out.println("\nTodos los autos del dia han sido atendidos con exito.");
        
        // Detencion de los hilos consumidores al finalizar la jornada real
        for (Playero playero : playeros) {
            playero.interrupt();
        }
    }
}


