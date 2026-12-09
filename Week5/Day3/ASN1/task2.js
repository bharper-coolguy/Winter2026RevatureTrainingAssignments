function evenOrOdd(num){
    // Apply the modulo function to determine the remainder after dividing by 2
    let isEven = num % 2;

    // If remainder is 0, number is even.
    if (isEven == 0) {
        console.log(`${num} is even.`);
    } // If remainder is 1 (only other option), number is odd.
    else {
        console.log(`${num} is odd.`)
    }
}

// Call the function a couple of times for demonstration purposes
evenOrOdd(5);
evenOrOdd(94);