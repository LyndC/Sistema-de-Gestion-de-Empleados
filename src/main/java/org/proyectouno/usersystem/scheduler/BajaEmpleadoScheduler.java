package org.proyectouno.usersystem.scheduler;

import org.proyectouno.usersystem.service.EmpleadoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor 
public class BajaEmpleadoScheduler {

	private final EmpleadoService empleadoService;
	
//@Scheduled(cron = "0 0 11 * * *")
public void ejecutarBajaAutomatica() {
	System.out.println("Inciando baja automática...");
	 int total = empleadoService.darBajaEmpleadosActivos();
	 System.out.println("Empleados dados de baja: " + total);
}
}
