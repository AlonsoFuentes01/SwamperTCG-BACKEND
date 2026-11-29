package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.Mazo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface MazoRepository extends JpaRepository<Mazo,Long> {
 List<Mazo> findByUsuario_CorreoOrderByIdDesc(String correo);
 Optional<Mazo> findByIdAndUsuario_Correo(Long id,String correo);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select m from Mazo m where m.id = :id and m.usuario.correo = :correo")
 Optional<Mazo> buscarPropioBloqueado(@Param("id") Long id,@Param("correo") String correo);
}
