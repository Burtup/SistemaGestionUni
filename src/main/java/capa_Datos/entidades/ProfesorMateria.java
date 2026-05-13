package capa_Datos.entidades;


public class ProfesorMateria {

  private int idProfesorMateria;
  private int idProfesor;
  private int idMateria;
  private String periodo;
  private String grupo;


  public int getIdProfesorMateria() {
    return idProfesorMateria;
  }

  public void setIdProfesorMateria(int idProfesorMateria) {
    this.idProfesorMateria = idProfesorMateria;
  }


  public int getIdProfesor() {
    return idProfesor;
  }

  public void setIdProfesor(int idProfesor) {
    this.idProfesor = idProfesor;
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


  public String getGrupo() {
    return grupo;
  }

  public void setGrupo(String grupo) {
    this.grupo = grupo;
  }

}
