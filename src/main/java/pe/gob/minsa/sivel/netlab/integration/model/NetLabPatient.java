package pe.gob.minsa.sivel.netlab.integration.model;

public class NetLabPatient {
    private String pacienteId;
    private String dni;
    private String nombres;
    private String apellidos;
    private String fechaNacimiento;
    private String genero;
    
    // Constructor, getters y setters
    public NetLabPatient() {}
    
    public NetLabPatient(String pacienteId, String dni, String nombres, String apellidos) {
        this.pacienteId = pacienteId;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
    }
    
    // Getters and setters...
    public String getPacienteId() { return pacienteId; }
    public void setPacienteId(String pacienteId) { this.pacienteId = pacienteId; }
    
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    
    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
}