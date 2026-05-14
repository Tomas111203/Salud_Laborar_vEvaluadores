/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/ClientSide/javascript.js to edit this template
 */
var usuario="";
var password="";

function autenticar() {      
    var usuario=document.getElementById("username");
    var password=document.getElementById("password");
    if (usuario.value.length>0) {        
        document.cookie="username="+usuario.value;
        document.cookie="password="+password.value;
        document.getElementById("Enviar").click();
    }
}
