package code;

import code.vue.FrameUML;
import code.vue.PanelPrincipal;

public class Controleur
{
	private FrameUML ihm;

	public Controleur()
	{
		this.ihm = new FrameUML(this);
	}

	public static void main(String[] arg)
	{
		new Controleur();
	}
}