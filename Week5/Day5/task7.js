async function postClicked(){
    let inId = document.getElementById("idEntry").value;
    let st = document.getElementById("status");
    try {
        getPost(inId);
    } catch (error){
        console.log(error.message);
    }
}

async function getPost(id){
    const results = document.getElementById("result");
    const st = document.getElementById("status");
    const res = await fetch(`https://jsonplaceholder.typicode.com/posts/${id}`);
    if (! res.ok) {
        st.textContent = "Post not found (404)";
        return new Error(`Response status : ${res.status}`);
    }
    let post = await res.json();

    let postDiv = document.createElement("div");

    let postTitle = document.createElement("h2");
    postTitle.textContent = post.title;
    postDiv.appendChild(postTitle);

    let postBody = document.createElement("p");
    postBody.textContent = post.body;
    postDiv.appendChild(postBody);

    results.appendChild(postDiv);
}
// id=1 and id=50 return valid posts, id=999 returns a 404 error that shows up in the console.


// fetch doesn't throw an error on a 404 response by itself because it only throws errors when network failures occur.
// A 404 response is not a network failure, as the server has responded.