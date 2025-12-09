import java.sql.Connection;
import java.sql.PreparedStatement;
public class Request{
	public boolean ajouterDemande(int idEtudiant, String type, String motif) {
		int typeId = getIdTypeDocument(type); // Convert type name to ID
    
		String query = "INSERT INTO demandes (id_type_document, id_demandeur, type_demandeur, motif, statut, urgence) " +
                   "VALUES (?, ?, 'etudiant', ?, 'en_attente', 0)";

		try (Connection con = DatabaseConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, typeId);  // Use the converted ID
			ps.setInt(2, idEtudiant);
			ps.setString(3, motif);

			return ps.executeUpdate() > 0;

    } 	catch (Exception e) {
    		e.printStackTrace();
    		return false;
 }
	}
}
