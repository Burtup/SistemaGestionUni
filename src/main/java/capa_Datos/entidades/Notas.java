package capa_Datos.entidades;


public class Notas {

  private int idNota;
  private int idEvaluacion;
  private int idEstudiante;
  private double nota;
  private String observaciones;


  public int getIdNota() {
    return idNota;
  }

  public void setIdNota(int idNota) {
    this.idNota = idNota;
  }


  public int getIdEvaluacion() {
    return idEvaluacion;
  }

  public void setIdEvaluacion(int idEvaluacion) {
    this.idEvaluacion = idEvaluacion;
  }


  public int getIdEstudiante() {
    return idEstudiante;
  }

  public void setIdEstudiante(int idEstudiante) {
    this.idEstudiante = idEstudiante;
  }


  public double getNota() {
    return nota;
  }

  public void setNota(double nota) {
    this.nota = nota;
  }


  public String getObservaciones() {
    return observaciones;
  }

  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }

}
