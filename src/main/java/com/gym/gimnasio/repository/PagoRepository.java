package com.gym.gimnasio.repository;

import com.gym.gimnasio.model.Pago;
import com.gym.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

//Repositorio para trabajar con los pagos
public interface PagoRepository extends JpaRepository <Pago, Long> {

    //Consultar el historial de pagos de un cliente
    List<Pago> findByClienteOrderByFechaPagoDescIdDesc(Usuario cliente);

    //Buscar el ultimo pago registrado de un cliente
    Optional<Pago> findFirstByClienteOrderByFechaPagoDescIdDesc(Usuario cliente);
    
}
