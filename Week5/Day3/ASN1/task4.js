function gradeBucketer(grade){
    // Switch statement based on the received grade.
    switch(true) {
        case (grade >= 90):
            return "A";
        case (grade >=75):
            return "B";
        case (grade >=50):
            return "C";
        default:
            return "Fail"
    }
}

//Call function and print the results.
console.log(gradeBucketer(95));
console.log(gradeBucketer(85));
console.log(gradeBucketer(53));
console.log(gradeBucketer(20));