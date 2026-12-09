function reverseString(str){
    let revStr = "";
    // Iterate through the given string backwards, concatenating each character
    for (let i = str.length - 1; i >=0; i--) {
        revStr += str.charAt(i);
    }
    return revStr;
}

// Print the reversed strings
console.log(reverseString("Apple"));
console.log(reverseString("Hello"));