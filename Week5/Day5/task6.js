function getUsers(){
    let results = document.getElementById("result");
    results.innerHTML=""; // using innerHTML here to wipe contents, not to create any elements
    let st = document.getElementById("status");
    st.textContent = "Loading..."
    setTimeout(()=>fetch("https://jsonplaceholder.typicode.com/users")
        .then(response => response.json())
        .then(data => {
            st.textContent = "";
            data.forEach(user => {
                let outputDiv = document.createElement("div");

                let outputName = document.createElement("h3");
                outputName.textContent = user.name;
                outputDiv.appendChild(outputName);

                let outputEmail = document.createElement("p");
                outputEmail.textContent = user.email;
                outputDiv.appendChild(outputEmail);

                let outputCity = document.createElement("p");
                outputCity.textContent = user.address.city;
                outputDiv.appendChild(outputCity);

                results.appendChild(outputDiv);
            })
        }).catch((error) =>{
            st.textContent = `Error! Error message as follows: ${error}`;
        }), 1000);
}