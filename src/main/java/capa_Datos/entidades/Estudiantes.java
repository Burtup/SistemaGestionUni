package capa_Datos.entidades;


public class Estudiantes {

  private int idEstudiante;
  private int idUsuario;
  private String codigoEstudiantil;
  private int semestre;
  private double promedioGeneral;


  public int getIdEstudiante() {
    return idEstudiante;
  }

  public void setIdEstudiante(int idEstudiante) {
    this.idEstudiante = idEstudiante;
  }


  public int getIdUsuario() {
    return idUsuario;
  }

  public void setIdUsuario(int idUsuario) {
    this.idUsuario = idUsuario;
  }


  public String getCodigoEstudiantil() {
    return codigoEstudiantil;
  }

  public void setCodigoEstudiantil(String codigoEstudiantil) {
    this.codigoEstudiantil = codigoEstudiantil;
  }


  public int getSemestre() {
    return semestre;
  }

  public void setSemestre(int semestre) {
    this.semestre = semestre;
  }


  public double getPromedioGeneral() {
    return promedioGeneral;
  }

  public void setPromedioGeneral(double promedioGeneral) {
    this.promedioGeneral = promedioGeneral;
  }

}
