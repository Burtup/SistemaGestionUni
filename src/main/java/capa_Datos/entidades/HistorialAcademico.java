package capa_Datos.entidades;


public class HistorialAcademico {

  private int idHistorial;
  private int idEstudiante;
  private int idMateria;
  private double notaFinal;
  private String periodo;
  private String estado;


  public int getIdHistorial() {
    return idHistorial;
  }

  public void setIdHistorial(int idHistorial) {
    this.idHistorial = idHistorial;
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


  public double getNotaFinal() {
    return notaFinal;
  }

  public void setNotaFinal(double notaFinal) {
    this.notaFinal = notaFinal;
  }


  public String getPeriodo() {
    return periodo;
  }

  public void setPeriodo(String periodo) {
    this.periodo = periodo;
  }


  public String getEstado() {
    return estado;
  }

  public void setEstado(String estado) {
    this.estado = estado;
  }

}
