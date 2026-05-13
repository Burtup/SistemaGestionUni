package capa_Datos.entidades;


public class Profesores {

  private int idProfesor;
  private int idUsuario;
  private String codigoDocente;
  private String especialidad;
  private String tituloAcademico;


  public int getIdProfesor() {
    return idProfesor;
  }

  public void setIdProfesor(int idProfesor) {
    this.idProfesor = idProfesor;
  }


  public int getIdUsuario() {
    return idUsuario;
  }

  public void setIdUsuario(int idUsuario) {
    this.idUsuario = idUsuario;
  }


  public String getCodigoDocente() {
    return codigoDocente;
  }

  public void setCodigoDocente(String codigoDocente) {
    this.codigoDocente = codigoDocente;
  }


  public String getEspecialidad() {
    return especialidad;
  }

  public void setEspecialidad(String especialidad) {
    this.especialidad = especialidad;
  }


  public String getTituloAcademico() {
    return tituloAcademico;
  }

  public void setTituloAcademico(String tituloAcademico) {
    this.tituloAcademico = tituloAcademico;
  }

}
