/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: UsuarioService.java
 * Descripción: Contiene las reglas para registrar, buscar, actualizar y desactivar usuarios.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.service;

import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Clase encargada de manejar las reglas de los usuarios.
 * Permite registrar, buscar, actualizar, desactivar y recuperar contraseñas.
 */
@Service
public class UsuarioService {

    //Repositorio para trabajar con usuarios
    private final UsuarioRepository repo;

    //Crifrar la contraseña
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor que recibe el repositorio y la herramienta para proteger contraseñas.
     * @param repo permite realizar operaciones con usuarios.
     * @param passwordEncoder permite proteger las contraseñas.
     */
    public UsuarioService(UsuarioRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Busca todos los usuarios o filtra por nombre.
     * @param q nombre que se desea buscar.
     * @return lista de usuarios encontrados.
     */
    public List<Usuario> listar(String q) {

        //Si no se escribe nada, solo se van a mostrar todos los usuarios
        if (q == null || q.isBlank()){
            return repo.findAll();
        }

        return repo.findByNombreIgnoreCaseContaining(q);
    }

    /**
     * Busca un usuario por su identificador.
     * @param id número que identifica al usuario.
     * @return usuario encontrado.
     * @throws IllegalArgumentException si el usuario no existe.
     */
    public Usuario buscarPorId(Long id) {

        return repo.findById(id).
                 orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado" + id));
    }

    /**
     * Busca un usuario por su correo electrónico.
     *
     * @param email correo electrónico del usuario.
     * @return usuario encontrado.
     * @throws IllegalArgumentException si el usuario no existe.
     */
    public Usuario buscarPorEmail(String email) {
        return repo.findByEmail(email)
                 .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado:" + email));
    }

    /**
     * Registra un usuario nuevo y protege su contraseña antes de guardarla.
     *
     * @param usuario datos del usuario que se desea registrar.
     * @return usuario guardado en la base de datos.
     * @throws IllegalArgumentException si el correo o la cédula ya existen,
     * o si la contraseña no cumple con los requisitos.
     */
    @Transactional
    public Usuario crear(Usuario usuario){

        //Comprobrar si el correo ya esta registrado
        if (repo.existsByEmail(usuario.getEmail())){
            throw new IllegalArgumentException("El correo ya esta registrado!");
        }

        //Comprobar si la cédula ya esta registrada
        if (repo.existsByCedula(usuario.getCedula())){
            throw new IllegalArgumentException("La cédula ya esta registrada!");
        }

        //Comprobar que la contraseña sea obligatoria
        if (usuario.getPassword() == null || usuario.getPassword().isBlank()){
            throw new IllegalArgumentException("La contraseña es obligatoria!");
        }

        //Comprobar que la contraseña tenga entre 8 y 12 caracteres
        if (usuario.getPassword().length() < 8 || usuario.getPassword().length() > 12) {
            throw new IllegalArgumentException("La contraseña debe tener entre 8 y 12 caracteres");
        }

        //Cifrar la contraseña antes de guardarla
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return repo.save(usuario);

    }

    /**
     * Actualiza los datos de un usuario.
     * Comprueba que el correo y la cédula no estén registrados por otra persona.
     *
     * @param id número que identifica al usuario que se desea actualizar.
     * @param datos nuevos datos del usuario.
     * @return usuario con los datos actualizados.
     * @throws IllegalArgumentException si el usuario no existe,
     * el correo o la cédula ya están registrados, o la nueva contraseña no cumple los requisitos.
     */
    @Transactional
    public Usuario actualizar(Long id, Usuario datos){

        //Buscar el usuario que se quiere modificar
        Usuario existente = buscarPorId(id);

        //Comprobar si el correo ya esta registrado
        if (!existente.getEmail().equals(datos.getEmail())
                && repo.existsByEmail(datos.getEmail())){
            throw new IllegalArgumentException("El correo ya esta registrado!");
        }

        //Comprobar si la cédula ya esta registrada
        if (!existente.getCedula().equals(datos.getCedula())
                && repo.existsByCedula(datos.getCedula())){
            throw new IllegalArgumentException("La cédula ya esta registrada!");
        }

        //Actualizar los datos del usuario
        existente.setNombre(datos.getNombre());
        existente.setCedula(datos.getCedula());
        existente.setEmail(datos.getEmail());
        existente.setTelefono(datos.getTelefono());
        existente.setRol(datos.getRol());

        //Actualizar el estado del usuario
        existente.setActivo(datos.isActivo());

        //Cambiar la contraseña si se proporciona una nueva
        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {

            //Comprobar que la contraseña tenga entre 8 y 12 caracteres
            if (datos.getPassword().length() < 8 || datos.getPassword().length() > 12){
                throw new IllegalArgumentException("La contraseña debe tener entre 8 y 12 caracteres");
            }

            //Cifrar la nueva contraseña antes de guardarla
            existente.setPassword(passwordEncoder.encode(datos.getPassword()));
        }

        return repo.save(existente);
    }

    /**
     * Actualiza los datos personales del perfil de un cliente.
     * No modifica el correo electrónico ni el rol del usuario.
     *
     * @param id número que identifica al usuario.
     * @param datos nuevos datos personales.
     * @return usuario con el perfil actualizado.
     * @throws IllegalArgumentException si el usuario no existe,
     * la cédula ya pertenece a otra persona o la nueva contraseña no cumple los requisitos.
     */
    @Transactional 
    public Usuario actualizarPerfil(Long id, Usuario datos) {

        //Buscar el usuario que se quiere modificar
        Usuario existente = buscarPorId(id);

        //Comprobar si la cédula ya pertence a otro
        if (!existente.getCedula().equals(datos.getCedula()) && repo.existsByCedulaAndIdNot(datos.getCedula(), id)) {
            throw new IllegalArgumentException("La cédula ya esta registrada!");

        }

        //Actualizar los datos personales
        existente.setNombre(datos.getNombre());
        existente.setCedula(datos.getCedula());
        existente.setTelefono(datos.getTelefono());

        //Cambiar la contraseña si se da una nueva
         if (datos.getPassword() != null && !datos.getPassword().isBlank()) {

            //Comprobar que la contraseña tenga entre 8 y 12 caracteres
            if (datos.getPassword().length() < 8 || datos.getPassword().length() > 12){
                throw new IllegalArgumentException("La contraseña debe tener entre 8 y 12 caracteres");
            }

            //Cifrar la nueva contraseña antes de guardarla
            existente.setPassword(passwordEncoder.encode(datos.getPassword()));
        }

        return repo.save(existente);

    }

    /**
     * Desactiva la cuenta de un usuario sin eliminarlo de la base de datos.
     *
     * @param id número que identifica al usuario.
     * @throws IllegalArgumentException si el usuario no existe.
     */
    @Transactional
    public void desactivar(Long id) {
        //Buscar el usuario
        Usuario usuario = buscarPorId(id);
        //Cambiar el estado a inactivo
        usuario.setActivo(false);
        repo.save(usuario);
    }

    /**
     * Busca los entrenadores que tienen su cuenta activa.
     *
     * @return lista de entrenadores activos.
     */
    public List<Usuario> listarEntrenadores(){
        return repo.findByRolAndActivoTrue("ENTRENADOR");
    }

    /**
     * Permite recuperar la contraseña usando el correo y la cédula.
     * Comprueba que la cuenta esté activa y protege la nueva contraseña.
     *
     * @param email correo electrónico del usuario.
     * @param cedula cédula del usuario.
     * @param nuevaPassword nueva contraseña que desea utilizar.
     * @throws IllegalArgumentException si los datos no coinciden,
     * la cuenta está inactiva o la contraseña no cumple los requisitos.
     */
    @Transactional 
    public void recuperarPassword(String email, String cedula, String nuevaPassword) {

        //Buscar el usuario por medio de correo y cedula
        Usuario usuario = repo.findByEmailAndCedula(email, cedula).orElseThrow(() -> new IllegalArgumentException("El correo electronico o cédula no coinciden"));

        //Comprobar que la cuenta se encuentre activa
        if (!usuario.isActivo()){
            throw new IllegalArgumentException("La cuenta esta inactiva");

        }

        //Comprobar que la nueva contraseña no este vacia
        if (nuevaPassword == null || nuevaPassword.isBlank()){
            throw new IllegalArgumentException("La contraseña es obligatoria");

        }

        //Comprobar que la contraseña cumpla con el maximo y minimo de caracteres
        if (nuevaPassword.length() < 8 || nuevaPassword.length() > 12){
            throw new IllegalArgumentException("La contraseña debe tener entre 8 y 12 caracteres");
        }

        //Cifrado de la nueva contraseña con BCrypt
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));

        //Guardar la nueva contraseña del usuario
        repo.save(usuario);
    }
    
}
