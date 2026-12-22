import worker from '../relay/index.js'
import {DatabaseSync} from "node:sqlite"
import assert from 'node:assert/strict'
const d=new DatabaseSync(':memory:')
const DB={prepare(sql){return {bind(...v){this.v=v;return this},run(){return {meta:d.prepare(sql).run(...this.v||[])}},first(){return d.prepare(sql).get(...this.v||[])},all(){return {results:d.prepare(sql).all(...this.v||[])}}}},async batch(a){return a.map(x=>x.all())}}
const call=async(s,path='v48')=>(await worker.fetch(new Request('https://example.org/'+path,{method:'POST',body:s}),{DB})).text()
let codes=new Set()
for(let i=0;i<160;i++){let [c,k]=(await call('create|||Pilot')).split('|');assert.match(c,/^[0-9]{4}$/);assert(!codes.has(c));codes.add(c)}
const code=[...codes][0]
assert.equal((await call('join|'+code+'||Friend')).split('|')[1],'1')
assert.match(await call('create|||Pilot','v42'),/^[A-F0-9]{8}\|/)
for(let s of ['A123','123','12345',''])assert.equal(await call('join|'+s+'||Friend'),'!Check room code')
console.log('PASS 160 unique rooms, join, legacy creation and invalid codes')
