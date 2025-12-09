package controller;

import model.Request;

public class RequestController {
	private Request model = new Request();

	public void createRequest(int studentId, String type, String motif) {
	   try {
	       model. ajouterDemande(studentId, type, motif);
	   } catch (Exception e) {
	        e.printStackTrace();
	        }
	    }


}
