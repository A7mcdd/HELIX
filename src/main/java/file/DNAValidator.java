package file;

public class DNAValidator {

    //remove outer spaces and turn it to uppercase
    public static String normalizeDNA(String dna){
        if (dna == null){
            return "";
        }
        return dna.trim().toUpperCase();
    }

    //check char is valid DNA base
    public static boolean isValidBase(char base){
        return base =='A' ||base =='C'||base =='G'||base =='T';
    }
    //return invalid char index
    public static int findInvalidPosition(String dna){
        if (dna==null){return -1;}

        for (int i = 0; i < dna.length(); i++) {
            if(!isValidBase(dna.charAt(i))){
                return i;
            }
        }

        return -1;
    }

    public static boolean isValidDNA(String dna){
        if (dna == null || dna.isEmpty()){return false;}
        return  findInvalidPosition(dna) == -1;
    }

    public static boolean isValidId(String id){
        if (id == null || id.isEmpty()) {return false;}
        for (int i = 0; i < id.length(); i++) {
            char ch = id.charAt(i);
            if(Character.isWhitespace(ch) || ch == ','){return false;}
        }
        return true;
    }
}
