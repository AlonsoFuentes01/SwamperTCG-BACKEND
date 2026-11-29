package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.*;
import com.example.swampertcg_backend.repository.*;
import com.example.swampertcg_backend.dto.MazoDto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Service @RequiredArgsConstructor @Transactional(readOnly=true)
public class MazoService {
 private final MazoRepository mazos;
 private final UsuarioRepository usuarios;
 private final ProductoRepository productos;
 private final ImagenRepository imagenes;
 private String correo(String c) { return c.trim().toLowerCase(Locale.ROOT); }
 private ResponseStatusException falta(String mensaje) { return new ResponseStatusException(HttpStatus.NOT_FOUND,mensaje); }
 private Mazo propio(String c,Long id,boolean bloqueo) {
  return (bloqueo ? mazos.buscarPropioBloqueado(id,correo(c)) : mazos.findByIdAndUsuario_Correo(id,correo(c))).orElseThrow(()->falta("Mazo no encontrado"));
 }
 private Detalle detalle(Mazo m) {
  return new Detalle(m.getId(),m.getNombre(),m.getDescripcion(),m.getFechaCreacion(),m.getCartas().stream().map(c->{
   Producto p=c.getProducto();
   String imagen=imagenes.findByProducto_IdOrderByOrdenAscIdAsc(p.getId()).stream().findFirst().map(Imagen::getUrl).orElse(null);
   return new Carta(p.getId(),p.getNombre(),imagen,p.getPrecio(),c.getCantidad());
  }).toList());
 }
 private void datos(Mazo m,Datos d) { m.setNombre(d.nombre().trim()); m.setDescripcion(d.descripcion()); }
 public List<Detalle> listar(String c) { return mazos.findByUsuario_CorreoOrderByIdDesc(correo(c)).stream().map(this::detalle).toList(); }
 public Detalle buscar(String c,Long id) { return detalle(propio(c,id,false)); }
 @Transactional public Detalle crear(String c,Datos d) { Mazo m=new Mazo(); m.setUsuario(usuarios.findByCorreo(correo(c)).orElseThrow(()->falta("Usuario no encontrado"))); datos(m,d); return detalle(mazos.save(m)); }
 @Transactional public Detalle editar(String c,Long id,Datos d) { Mazo m=propio(c,id,true); datos(m,d); return detalle(m); }
 @Transactional public void eliminar(String c,Long id) { mazos.delete(propio(c,id,true)); }
 private Optional<MazoCarta> carta(Mazo m,Long pid) { return m.getCartas().stream().filter(x->x.getProducto().getId().equals(pid)).findFirst(); }
 @Transactional public Detalle agregar(String c,Long id,Agregar d) {
  Mazo m=propio(c,id,true); MazoCarta x=carta(m,d.productoId()).orElse(null);
  if(x==null) { x=new MazoCarta(); x.setMazo(m); x.setProducto(productos.findById(d.productoId()).orElseThrow(()->falta("Producto no encontrado"))); x.setCantidad(d.cantidad()); m.getCartas().add(x); }
  else { try { x.setCantidad(Math.addExact(x.getCantidad(),d.cantidad())); } catch(ArithmeticException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cantidad demasiado grande"); } }
  mazos.flush(); return detalle(m);
 }
 @Transactional public Detalle cambiar(String c,Long id,Long pid,Cantidad d) { Mazo m=propio(c,id,true); carta(m,pid).orElseThrow(()->falta("Carta no encontrada")).setCantidad(d.cantidad()); return detalle(m); }
 @Transactional public void quitar(String c,Long id,Long pid) { Mazo m=propio(c,id,true); m.getCartas().remove(carta(m,pid).orElseThrow(()->falta("Carta no encontrada"))); }
}
