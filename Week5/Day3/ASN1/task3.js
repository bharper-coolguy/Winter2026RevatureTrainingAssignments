// Accept input of three variables (ideally numbers, but cannot be for sure in javascript)
function findMaxOfThree(first, second, third){
    // This function also returns the largest number, as you would want it to do if it were being used in an actual program.

    //If the first number is greater than the other two, it must be the largest number.
    if (first >= second && first >= third){
        console.log(`${first} is the larges number!`);
        return first;
    } // If the second number is greater than the third, given that it's already been determined to be greater than the first it must be the largest.
    else if (second >= third){
        console.log(`${second} is the largest number!`);
        return second;
    } // If neither of the other two cases have occurred, the third number must be the largest by process of elimination.
    else {
        console.log(`${third} is the largest number!`);
        return third;
    }
}

// Call the function a few times for demonstration purposes.
findMaxOfThree(1,2,3);
findMaxOfThree(50, 49, -50);
findMaxOfThree(25, 100, 50);