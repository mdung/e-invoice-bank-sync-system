import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  Box,
  Button,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  IconButton,
} from '@mui/material'
import { Add as AddIcon, Edit as EditIcon } from '@mui/icons-material'
import { api } from '../../api/axios'

export default function BankAccounts() {
  const [open, setOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const queryClient = useQueryClient()

  const { data: accounts = [] } = useQuery({
    queryKey: ['bank-accounts'],
    queryFn: async () => {
      const response = await api.get('/bank-accounts')
      return response.data.data
    },
  })

  const saveMutation = useMutation({
    mutationFn: (data) => {
      if (data.id) {
        return api.put(`/bank-accounts/${data.id}`, data)
      }
      return api.post('/bank-accounts', data)
    },
    onSuccess: () => {
      queryClient.invalidateQueries(['bank-accounts'])
      setOpen(false)
      setEditing(null)
    },
  })

  const handleSubmit = (e) => {
    e.preventDefault()
    const formData = new FormData(e.target)
    const account = {
      id: editing?.id,
      bankName: formData.get('bankName'),
      accountNumber: formData.get('accountNumber'),
      iban: formData.get('iban'),
      currency: formData.get('currency'),
      integrationType: formData.get('integrationType'),
      apiUrl: formData.get('apiUrl'),
      clientId: formData.get('clientId'),
      clientSecret: formData.get('clientSecret'),
      apiKey: formData.get('apiKey'),
    }
    saveMutation.mutate(account)
  }

  return (
    <div>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <h2>Bank Accounts</h2>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={() => {
            setEditing(null)
            setOpen(true)
          }}
        >
          Add Bank Account
        </Button>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Bank Name</TableCell>
              <TableCell>Account Number</TableCell>
              <TableCell>IBAN</TableCell>
              <TableCell>Currency</TableCell>
              <TableCell>Integration Type</TableCell>
              <TableCell>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {accounts.map((account) => (
              <TableRow key={account.id}>
                <TableCell>{account.bankName}</TableCell>
                <TableCell>{account.accountNumber}</TableCell>
                <TableCell>{account.iban}</TableCell>
                <TableCell>{account.currency}</TableCell>
                <TableCell>{account.integrationType}</TableCell>
                <TableCell>
                  <IconButton size="small" onClick={() => {
                    setEditing(account)
                    setOpen(true)
                  }}>
                    <EditIcon />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="md" fullWidth>
        <form onSubmit={handleSubmit}>
          <DialogTitle>{editing ? 'Edit' : 'Add'} Bank Account</DialogTitle>
          <DialogContent>
            <TextField fullWidth margin="normal" name="bankName" label="Bank Name" required defaultValue={editing?.bankName} />
            <TextField fullWidth margin="normal" name="accountNumber" label="Account Number" required defaultValue={editing?.accountNumber} />
            <TextField fullWidth margin="normal" name="iban" label="IBAN" defaultValue={editing?.iban} />
            <TextField fullWidth margin="normal" name="currency" label="Currency" defaultValue={editing?.currency || 'USD'} />
            <TextField
              fullWidth
              margin="normal"
              name="integrationType"
              label="Integration Type"
              select
              SelectProps={{ native: true }}
              defaultValue={editing?.integrationType || 'MANUAL_FILE_UPLOAD'}
            >
              <option value="MANUAL_FILE_UPLOAD">Manual File Upload</option>
              <option value="API">API</option>
              <option value="BOTH">Both</option>
            </TextField>
            <TextField fullWidth margin="normal" name="apiUrl" label="API URL" defaultValue={editing?.apiUrl} />
            <TextField fullWidth margin="normal" name="clientId" label="Client ID" defaultValue={editing?.clientId} />
            <TextField fullWidth margin="normal" name="clientSecret" label="Client Secret" type="password" defaultValue={editing?.clientSecret} />
            <TextField fullWidth margin="normal" name="apiKey" label="API Key" defaultValue={editing?.apiKey} />
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpen(false)}>Cancel</Button>
            <Button type="submit" variant="contained">Save</Button>
          </DialogActions>
        </form>
      </Dialog>
    </div>
  )
}

