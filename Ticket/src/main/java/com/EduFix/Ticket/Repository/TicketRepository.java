package com.EduFix.Ticket.Repository;

import com.EduFix.Ticket.Model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    List<Ticket> findAllByOrderByIdDesc();
    List<Ticket> findAllByCreadoPorOrderByIdDesc(String creadoPor);
}