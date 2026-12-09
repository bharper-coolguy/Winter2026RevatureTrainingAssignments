
function countVowels(str){
    // Convert the string into an array of characters
    let charArr = Array.from(str);
    // Filter the array to contain only vowels
    let vowelsArr = charArr.filter((c) => charIsVowel(c));
    return vowelsArr.length;
}

function charIsVowel(char){
    //If character is in the string "aeiou" (all vowels), it's a vowel
    if ("aeiou".includes(char.toLowerCase())){
        return true;
    }
    return false;
}

//Example usage
console.log(`There are ${countVowels("funniestest")} vowels in funniestest`);