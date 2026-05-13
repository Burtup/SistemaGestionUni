package capa_Datos.entidades;


public class Evaluaciones {

  private int idEvaluacion;
  private int idMateria;
  private int idProfesor;
  private String nombre;
  private double porcentaje;
  private java.sql.Date fecha;


  public int getIdEvaluacion() {
    return idEvaluacion;
  }

  public void setIdEvaluacion(int idEvaluacion) {
    this.idEvaluacion = idEvaluacion;
  }


  public int getIdMateria() {
    return idMateria;
  }

  public void setIdMateria(int idMateria) {
    this.idMateria = idMateria;
  }


  public int getIdProfesor() {
    return idProfesor;
  }

  public void setIdProfesor(int idProfesor) {
    this.idProfesor = idProfesor;
  }


  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }


  public double getPorcentaje() {
    return porcentaje;
  }

  public void setPorcentaje(double porcentaje) {
    this.porcentaje = porcentaje;
  }


  public java.sql.Date getFecha() {
    return fecha;
  }

  public void setFecha(java.sql.Date fecha) {
    this.fecha = fecha;
  }

}
