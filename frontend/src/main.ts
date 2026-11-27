import 'zone.js';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors, HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, inject, NgZone } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { API_BASE_URL } from './api-config.generated';

interface User { id:number; name:string; email:string; role:'ADMIN'|'USER'; createdAt:string }
interface Address { id:number; street:string; number:string; complement:string; neighborhood:string; city:string; state:string; cep:string; userId:number; userName:string; createdAt:string }
interface Page<T> { content:T[]; totalElements:number; totalPages:number; number:number }
interface Token { token:string; user:User }
interface Cep { logradouro:string; complemento:string; bairro:string; localidade:string; uf:string }
const API = API_BASE_URL;
const authInterceptor: HttpInterceptorFn = (req,next) => { const token=sessionStorage.getItem('token'); return next(token ? req.clone({setHeaders:{Authorization:`Bearer ${token}`}}) : req); };

@Component({selector:'app-root', standalone:true, imports:[CommonModule,FormsModule], templateUrl:'./app.html'})
class AppComponent {
 private http=inject(HttpClient); private cdr=inject(ChangeDetectorRef); private zone=inject(NgZone);
 user:User|null=null; authMode:'login'|'register'='login'; section:'addresses'|'users'='addresses';
 login={email:'',password:''}; register={name:'',email:'',password:''};
 addresses:Address[]=[]; users:User[]=[]; addressPage=0; addressPages=0; addressTotal=0; userPage=0; userPages=0; userTotal=0;
 userSort='name'; direction='asc'; addressSort='createdAt'; addressDirection='desc'; loading=false; saving=false; lookupLoading=false; message=''; error='';
 dialog:'address'|'user'|null=null; editingId:number|null=null;
 addressForm=this.blankAddress(); userForm=this.blankUser();
 constructor(){ if(sessionStorage.getItem('token')) void this.restore(); }
 blankAddress(){return {cep:'',street:'',number:'',complement:'',neighborhood:'',city:'',state:'',userId:null as number|null};}
 blankUser(){return {name:'',email:'',password:''};}
 private async call<T>(method:string,path:string,body?:unknown):Promise<T>{try{return await firstValueFrom(this.http.request<T>(method,API+path,{body}));}finally{setTimeout(()=>this.zone.run(()=>this.cdr.detectChanges()),0);}}
 private fail(e:unknown){const err=e as HttpErrorResponse; if(err.status===401 && this.user){this.logout();this.error='Sua sessão expirou. Entre novamente.';return;} this.error=err.error?.message || 'Não foi possível concluir a operação. Verifique a conexão com a API.';}
 private ok(s:string){this.error='';this.message=s;setTimeout(()=>{if(this.message===s)this.message='';},4000);}
 async restore(){try{this.user=await this.call<User>('GET','/users/me');await this.refresh();}catch(e){this.logout();this.fail(e);}}
 async authenticate(){this.error='';this.loading=true;try{if(this.authMode==='register'){await this.call('POST','/auth/register',this.register);this.login.email=this.register.email;this.login.password=this.register.password;this.authMode='login';this.ok('Conta criada. Entre para continuar.');}else{const result=await this.call<Token>('POST','/auth/login',this.login);sessionStorage.setItem('token',result.token);this.user=result.user;this.login.password='';await this.refresh();}}catch(e){this.fail(e);}finally{this.loading=false;}}
 logout(){sessionStorage.removeItem('token');this.user=null;this.addresses=[];this.users=[];this.dialog=null;this.section='addresses';}
 async refresh(){this.loading=true;try{if(this.section==='addresses'){const p=await this.call<Page<Address>>('GET',`/addresses?page=${this.addressPage}&size=8&sort=${this.addressSort}&direction=${this.addressDirection}`);this.addresses=p.content;this.addressPages=p.totalPages;this.addressTotal=p.totalElements;}else if(this.user?.role==='ADMIN'){const p=await this.call<Page<User>>('GET',`/users?page=${this.userPage}&size=8&sort=${this.userSort}&direction=${this.direction}`);this.users=p.content;this.userPages=p.totalPages;this.userTotal=p.totalElements;}}catch(e){this.fail(e);}finally{this.loading=false;}}
 async switchSection(s:'addresses'|'users'){this.section=s;await this.refresh();}
 async changePage(delta:number){if(this.section==='addresses')this.addressPage+=delta;else this.userPage+=delta;await this.refresh();}
 async sortChanged(){this.addressPage=0;this.userPage=0;await this.refresh();}
 openAddress(a?:Address){this.error='';this.editingId=a?.id??null;this.addressForm=a?{cep:a.cep,street:a.street,number:a.number,complement:a.complement||'',neighborhood:a.neighborhood,city:a.city,state:a.state,userId:a.userId}:this.blankAddress();this.dialog='address';}
 openUser(u?:User){this.error='';this.editingId=u?.id??null;this.userForm=u?{name:u.name,email:u.email,password:''}:this.blankUser();this.dialog='user';}
 closeDialog(){this.dialog=null;this.error='';}
 async lookup(){this.error='';this.lookupLoading=true;try{const c=await this.call<Cep>('GET','/cep/'+encodeURIComponent(this.addressForm.cep));this.addressForm={...this.addressForm,street:c.logradouro||'',neighborhood:c.bairro||'',city:c.localidade||'',state:c.uf||'',complement:c.complemento||''};this.ok('CEP encontrado. Confira os dados e informe o número.');}catch(e){this.fail(e);}finally{this.lookupLoading=false;}}
 async saveAddress(){this.saving=true;this.error='';try{await this.call(this.editingId?'PUT':'POST',this.editingId?`/addresses/${this.editingId}`:'/addresses',this.addressForm);this.dialog=null;this.ok(this.editingId?'Endereço atualizado.':'Endereço cadastrado.');await this.refresh();}catch(e){this.fail(e);}finally{this.saving=false;}}
 async saveUser(){this.saving=true;this.error='';try{const body={...this.userForm,password:this.userForm.password||null};const u=await this.call<User>(this.editingId?'PUT':'POST',this.editingId?`/users/${this.editingId}`:'/users',body);if(this.user?.id===u.id && this.userForm.password){this.logout();this.ok('Senha atualizada. Entre novamente.');return;}if(this.user?.id===u.id)this.user=u;this.dialog=null;this.ok(this.editingId?'Usuário atualizado.':'Usuário cadastrado.');await this.refresh();}catch(e){this.fail(e);}finally{this.saving=false;}}
 async deleteAddress(a:Address){if(!confirm('Excluir este endereço?'))return;try{await this.call('DELETE',`/addresses/${a.id}`);if(this.addresses.length===1&&this.addressPage>0)this.addressPage--;this.ok('Endereço excluído.');await this.refresh();}catch(e){this.fail(e);}}
 async deleteUser(u:User){if(!confirm(`Excluir ${u.name} e todos os seus endereços?`))return;try{await this.call('DELETE',`/users/${u.id}`);if(u.id===this.user?.id){this.logout();this.ok('Conta excluída.');return;}if(this.users.length===1&&this.userPage>0)this.userPage--;this.ok('Usuário excluído.');await this.refresh();}catch(e){this.fail(e);}}
}
bootstrapApplication(AppComponent,{providers:[provideHttpClient(withInterceptors([authInterceptor]))]}).catch(console.error);
