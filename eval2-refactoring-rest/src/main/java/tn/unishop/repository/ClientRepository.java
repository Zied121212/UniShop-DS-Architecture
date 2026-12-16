package tn.unishop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.unishop.model.Client;

public interface ClientRepository extends JpaRepository<Client, Integer> {
}
