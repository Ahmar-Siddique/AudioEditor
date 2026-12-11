public class SelectionTool{

	private int start;
	private int end;
	private boolean hasSelection;
	
	
	public SelectionTool(){

	start=-1;
	end=-1;
	hasSelection=false;
	}

	public int getStart(){

		return start;
	}
	public int getEnd(){

		return end;
	}


	public void setRange(int a, int b, int totalSamples){

	int max,min;

	if(a>b){

		max=a;
		min=b;
		}
	else{
		max=b;
		min=a;
		}
	

	if(min<0){min=0;}
	if(max>totalSamples){max=totalSamples;}
	
	if(max<=min){
	
		clear();
		return;
		}
	start=min;
	end=max;
	hasSelection=true;
	
	}
	public void clear(){
	
	start=-1;
	end=-1;
	hasSelection=false;
	}
	
	public boolean hasSelection(){
		
	return hasSelection;
	}


	public int selectionLength(){
	
	if (hasSelection==false){

		return 0;
	}
	else{

		return end-start;
		}
	
	}
	public boolean containSelection(int sampleIndex){

	if(hasSelection==true && sampleIndex>=start && sampleIndex<end){

		return true;
		}
	else{return false;}
	}

	public static void main(String args[]){

	SelectionTool s = new SelectionTool();
s.setRange(100, 500, 1000);
s.clear();
	System.out.println("reversed: " + s.hasSelection() + " " + s.selectionLength()
    	+ " " + s.getStart() + " " + s.getEnd());
	
	
	}
}