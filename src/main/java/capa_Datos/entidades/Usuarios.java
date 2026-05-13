package capa_Datos.entidades;


public class Usuarios {

  private int idUsuario;
  private String nombre;
  private String apellido;
  private String correo;
  private String passwordHash;
  private boolean estado;
  private java.sql.Timestamp fechaCreacion;

  //  Se usa Integer para los casos donde este valor sea 'null'
  private Integer idSupervisor;


  public int getIdUsuario() {
    return idUsuario;
  }

  public void setIdUsuario(int idUsuario) {
    this.idUsuario = idUsuario;
  }


  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }


  public String getApellido() {
    return apellido;
  }

  public void setApellido(String apellido) {
    this.apellido = apellido;
  }


  public String getCorreo() {
    return correo;
  }

  public void setCorreo(String correo) {
    this.correo = correo;
  }


  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }


  public boolean getEstado() {
    return estado;
  }

  public void setEstado(boolean estado) {
    this.estado = estado;
  }


  public java.sql.Timestamp getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(java.sql.Timestamp fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }


  public Integer getIdSupervisor() {
    return idSupervisor;
  }

  public void setIdSupervisor(Integer idSupervisor) {
    this.idSupervisor = idSupervisor;
  }

}
