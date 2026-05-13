package capa_Datos.entidades;


public class Matriculas {

  private int idMatricula;
  private int idEstudiante;
  private int idMateria;
  private String periodo;
  private java.sql.Timestamp fechaMatricula;
  private String estado;


  public int getIdMatricula() {
    return idMatricula;
  }

  public void setIdMatricula(int idMatricula) {
    this.idMatricula = idMatricula;
  }


  public int getIdEstudiante() {
    return idEstudiante;
  }

  public void setIdEstudiante(int idEstudiante) {
    this.idEstudiante = idEstudiante;
  }


  public int getIdMateria() {
    return idMateria;
  }

  public void setIdMateria(int idMateria) {
    this.idMateria = idMateria;
  }


  public String getPeriodo() {
    return periodo;
  }

  public void setPeriodo(String periodo) {
    this.periodo = periodo;
  }


  public java.sql.Timestamp getFechaMatricula() {
    return fechaMatricula;
  }

  public void setFechaMatricula(java.sql.Timestamp fechaMatricula) {
    this.fechaMatricula = fechaMatricula;
  }


  public String getEstado() {
    return estado;
  }

  public void setEstado(String estado) {
    this.estado = estado;
  }

}
